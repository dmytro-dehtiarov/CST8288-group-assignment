package cst8288.group1.ckc.business.ledger;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.ledger.TransactionDao;
import cst8288.group1.ckc.transferobjects.enums.TransactionSource;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;
import cst8288.group1.ckc.transferobjects.ledger.Transaction;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * The member ledger. Every credit and debit in the application goes through {@link #record};
 * no other module calculates an amount.
 *
 * @author Dmytro Dehtiarov
 */
public class LedgerBusinessLogic {

    private static final BigDecimal TRAINING_RATE_PER_HOUR = new BigDecimal("20.00");
    private static final BigDecimal MAINTENANCE_RATE_PER_HOUR = new BigDecimal("15.00");
    private static final int MAX_DESCRIPTION_LENGTH = 255;

    private final TransactionDao transactionDao;
    private final Map<TransactionSource, CreditStrategy> strategies = new EnumMap<>(TransactionSource.class);

    /**
     * Creates the ledger.
     *
     * @param dao storage for transactions
     */
    public LedgerBusinessLogic(TransactionDao dao) {
        this.transactionDao = Objects.requireNonNull(dao, "dao");
        strategies.put(TransactionSource.DONATION, new PerUnitStrategy(TransactionType.CREDIT));
        strategies.put(TransactionSource.CONSUMABLE_USE, new PerUnitStrategy(TransactionType.DEBIT));
        strategies.put(TransactionSource.EQUIPMENT_USE, new HourlyStrategy(TransactionType.DEBIT));
        strategies.put(TransactionSource.TRAINING, new FixedHourlyStrategy(TransactionType.CREDIT, TRAINING_RATE_PER_HOUR));
        strategies.put(TransactionSource.MAINTENANCE, new FixedHourlyStrategy(TransactionType.CREDIT, MAINTENANCE_RATE_PER_HOUR));
    }

    /**
     * Records a credit or a debit. The ledger picks the rule for the source, calculates the amount,
     * decides whether it is a credit or a debit, and saves the transaction.
     *
     * <table>
     *   <caption>What to pass for each source</caption>
     *   <tr><th>source</th><th>units</th><th>unitRate</th><th>result</th></tr>
     *   <tr><td>DONATION</td><td>quantity</td><td>consumable credit value per unit</td><td>credit</td></tr>
     *   <tr><td>CONSUMABLE_USE</td><td>quantity</td><td>consumable credit value per unit</td><td>debit</td></tr>
     *   <tr><td>EQUIPMENT_USE</td><td>minutes</td><td>equipment credit rate per hour</td><td>debit</td></tr>
     *   <tr><td>TRAINING</td><td>minutes</td><td>{@code null}</td><td>credit</td></tr>
     *   <tr><td>MAINTENANCE</td><td>minutes</td><td>{@code null}</td><td>credit</td></tr>
     * </table>
     *
     * @param userId the member who earns or pays
     * @param source the activity
     * @param units the quantity or the minutes, see the table
     * @param unitRate the price of one unit, or {@code null} where the table says so
     * @param description a short note for the statement, for example "Session 3: OVN-001"
     * @return the saved transaction
     * @throws ValidationException if units are not positive or a required rate is missing, or amount
     * rounds to 0
     * @throws DaoException if saving fails
     */
    public Transaction record(int userId, TransactionSource source, BigDecimal units,
                              BigDecimal unitRate, String description)
            throws ValidationException, DaoException {
        Objects.requireNonNull(source, "source");
        if (units == null || units.signum() <= 0) {
            throw new ValidationException("Units must be more than 0");
        }
        CreditStrategy strategy = strategies.get(source);
        if (strategy == null) {
            throw new IllegalArgumentException("No amount rule for " + source + "; use pay() for payments");
        }

        BigDecimal amount = strategy.amount(units, unitRate).setScale(2, RoundingMode.HALF_UP);
        if (amount.signum() == 0) {
            throw new ValidationException("The amount is too small to record");
        }

        return transactionDao.add(new Transaction(
                userId,
                strategy.type(),
                source,
                amount,
                shortenDesc(description)
        ));
    }

    /**
     * Returns a member's balance: credits and payments minus debits, over all time.
     *
     * @param userId the member
     * @return the balance; negative when the member owes credits
     * @throws DaoException if reading fails
     */
    public BigDecimal getBalance(int userId) throws DaoException {
        List<Transaction> transactions = transactionDao.findByUser(userId);

        return sumTransactions(transactions);
    }

    /**
     * Returns a member's transactions for one calendar month, oldest first.
     *
     * @param userId the member
     * @param month the month
     * @return the transactions; empty when there are none
     * @throws DaoException if reading fails
     */
    public List<Transaction> getStatement(int userId, YearMonth month) throws DaoException {
        return transactionDao.findByUserAndMonth(userId, month);
    }

    /**
     * Returns what a member must settle for a month: the negative balance at the end of that month,
     * as a positive number, or zero when the member does not owe anything. It is due within
     * 10 days after the month ends.
     *
     * @param userId the member
     * @param month the month
     * @return the amount to settle, zero or positive
     * @throws DaoException if reading fails
     */
    public BigDecimal getAmountToSettle(int userId, YearMonth month) throws DaoException {
        LocalDateTime nextMonthStart = month.plusMonths(1).atDay(1).atStartOfDay();
        List<Transaction> upToMonthEnd = transactionDao.findByUser(userId).stream()
                .filter(t -> t.createdAt().isBefore(nextMonthStart))
                .toList();

        BigDecimal balance = sumTransactions(upToMonthEnd);
        if (balance.signum() >= 0) {
            return BigDecimal.ZERO;
        }
        return balance.negate();
    }

    /**
     * Records a payment. Payments are simulated: no payment details are collected.
     * A member can pay any amount; anything above what they owe stays as credit.
     *
     * @param userId the member who pays
     * @param amount the amount paid, more than 0 with at most 2 decimals
     * @return the saved payment
     * @throws ValidationException if the amount is not positive or has more than 2 decimals
     * @throws DaoException if saving fails
     */
    public Transaction pay(int userId, BigDecimal amount)
            throws ValidationException, DaoException {
        if (amount == null || amount.signum() <= 0) {
            throw new ValidationException("Payment must be more than 0");
        }
        if (amount.scale() > 2) {
            throw new ValidationException("Payments can have at most 2 decimals");
        }

        return transactionDao.add(new Transaction(
                userId,
                TransactionType.PAYMENT,
                TransactionSource.SETTLEMENT,
                amount,
                "Payment"
        ));
    }

    private static BigDecimal signed(Transaction transaction) {
        return switch (transaction.type()) {
            case CREDIT, PAYMENT -> transaction.amount();
            case DEBIT -> transaction.amount().negate();
        };
    }

    private static BigDecimal sumTransactions(List<Transaction> transactions) {
        BigDecimal balance = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            balance = balance.add(signed(transaction));
        }
        return balance;
    }

    private static String shortenDesc(String description) {
        if (description == null || description.length() < MAX_DESCRIPTION_LENGTH) {
            return description;
        }
        return description.substring(0, MAX_DESCRIPTION_LENGTH);
    }
}