package cst8288.group1.ckc.business.ledger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.dataaccess.ledger.TransactionDao;
import cst8288.group1.ckc.transferobjects.enums.TransactionSource;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;
import cst8288.group1.ckc.transferobjects.ledger.Transaction;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests ledger calculations and transaction recording with an in-memory DAO.
 *
 * @author Dmytro Dehtiarov
 */
class LedgerBusinessLogicTest {

    private static final int USER_ID = 42;

    @Test
    void recordsEquipmentUseAsDebit() throws Exception {
        FakeTransactionDao dao = new FakeTransactionDao();
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(dao);

        Transaction saved = ledger.record(USER_ID, TransactionSource.EQUIPMENT_USE,
                new BigDecimal("45"), new BigDecimal("12"), "oven");

        assertEquals(TransactionType.DEBIT, saved.type());
        assertEquals(TransactionSource.EQUIPMENT_USE, saved.source());
        assertAmount("9.00", saved.amount());
        assertEquals(saved, dao.transactions.getFirst());
    }

    @Test
    void recordRoundsCalculatedAmountToTwoDecimalPlaces() throws Exception {
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(new FakeTransactionDao());

        Transaction saved = ledger.record(USER_ID, TransactionSource.EQUIPMENT_USE,
                new BigDecimal("50"), new BigDecimal("5"), "equipment");

        assertAmount("4.17", saved.amount());
    }

    @Test
    void recordsMaintenanceAsCreditAtFixedRate() throws Exception {
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(new FakeTransactionDao());

        Transaction saved = ledger.record(USER_ID, TransactionSource.MAINTENANCE,
                new BigDecimal("120"), null, "maintenance");

        assertEquals(TransactionType.CREDIT, saved.type());
        assertAmount("30.00", saved.amount());
    }

    @Test
    void recordRejectsZeroUnits() {
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(new FakeTransactionDao());

        ValidationException exception = assertThrows(ValidationException.class,
                () -> ledger.record(USER_ID, TransactionSource.EQUIPMENT_USE,
                        BigDecimal.ZERO, new BigDecimal("12"), "oven"));

        assertEquals("Units must be more than 0", exception.getMessage());
    }

    @Test
    void recordRejectsAmountThatRoundsToZero() {
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(new FakeTransactionDao());

        ValidationException exception = assertThrows(ValidationException.class,
                () -> ledger.record(USER_ID, TransactionSource.DONATION,
                        new BigDecimal("0.001"), new BigDecimal("1.50"), "small donation"));

        assertEquals("The amount is too small to record", exception.getMessage());
    }

    @Test
    void recordRejectsSettlementSource() {
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(new FakeTransactionDao());

        assertThrows(IllegalArgumentException.class,
                () -> ledger.record(USER_ID, TransactionSource.SETTLEMENT,
                        BigDecimal.ONE, BigDecimal.ONE, "settlement"));
    }

    @Test
    void recordRejectsRateForMaintenance() {
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(new FakeTransactionDao());

        ValidationException exception = assertThrows(ValidationException.class,
                () -> ledger.record(USER_ID, TransactionSource.MAINTENANCE,
                        new BigDecimal("120"), new BigDecimal("15"), "maintenance"));

        assertEquals("Unit rate must be null, this strategy uses its own hourly rate",
                exception.getMessage());
    }

    @Test
    void preservesShortDescription() throws Exception {
        String description = "Short description";
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(new FakeTransactionDao());

        Transaction saved = ledger.record(USER_ID, TransactionSource.EQUIPMENT_USE,
                BigDecimal.ONE, BigDecimal.ONE, description);

        assertEquals(description, saved.description());
    }

    @Test
    void truncatesDescriptionTo255Characters() throws Exception {
        String description = "x".repeat(300);
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(new FakeTransactionDao());

        Transaction saved = ledger.record(USER_ID, TransactionSource.EQUIPMENT_USE,
                BigDecimal.ONE, BigDecimal.ONE, description);

        assertEquals(description.substring(0, 255), saved.description());
        assertEquals(255, saved.description().length());
    }

    @Test
    void recordsPaymentAsSettlementPayment() throws Exception {
        FakeTransactionDao dao = new FakeTransactionDao();
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(dao);

        Transaction payment = ledger.pay(USER_ID, new BigDecimal("25.00"));

        assertEquals(TransactionType.PAYMENT, payment.type());
        assertEquals(TransactionSource.SETTLEMENT, payment.source());
        assertAmount("25.00", payment.amount());
        assertEquals(payment, dao.transactions.getFirst());
    }

    @Test
    void overpaymentRemainsAsPositiveBalance() throws Exception {
        FakeTransactionDao dao = new FakeTransactionDao();
        dao.transactions.add(transaction(USER_ID, TransactionType.DEBIT, TransactionSource.EQUIPMENT_USE,
                "10.00", LocalDateTime.of(2025, 1, 1, 0, 0)));
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(dao);

        ledger.pay(USER_ID, new BigDecimal("25.00"));

        assertAmount("15.00", ledger.getBalance(USER_ID));
    }

    @Test
    void payRejectsZeroAmount() {
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(new FakeTransactionDao());

        ValidationException exception = assertThrows(ValidationException.class,
                () -> ledger.pay(USER_ID, BigDecimal.ZERO));

        assertEquals("Payment must be more than 0", exception.getMessage());
    }

    @Test
    void payRejectsAmountWithMoreThanTwoDecimals() {
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(new FakeTransactionDao());

        ValidationException exception = assertThrows(ValidationException.class,
                () -> ledger.pay(USER_ID, new BigDecimal("10.005")));

        assertEquals("Payments can have at most 2 decimals", exception.getMessage());
    }

    @Test
    void getBalanceAddsCreditsAndPaymentsAndSubtractsDebits() throws Exception {
        FakeTransactionDao dao = new FakeTransactionDao();
        dao.transactions.add(transaction(USER_ID, TransactionType.CREDIT, TransactionSource.DONATION, "10.00",
                LocalDateTime.of(2025, 1, 1, 0, 0)));
        dao.transactions.add(transaction(USER_ID, TransactionType.DEBIT, TransactionSource.EQUIPMENT_USE, "3.00",
                LocalDateTime.of(2025, 1, 2, 0, 0)));
        dao.transactions.add(transaction(USER_ID, TransactionType.PAYMENT, TransactionSource.SETTLEMENT, "2.00",
                LocalDateTime.of(2025, 1, 3, 0, 0)));
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(dao);

        assertAmount("9.00", ledger.getBalance(USER_ID));
    }

    @Test
    void getAmountToSettleIgnoresTransactionsAfterRequestedMonth() throws Exception {
        FakeTransactionDao dao = new FakeTransactionDao();
        dao.transactions.add(transaction(USER_ID, TransactionType.DEBIT, TransactionSource.EQUIPMENT_USE, "10.00",
                LocalDateTime.of(2025, 11, 15, 12, 0)));
        dao.transactions.add(transaction(USER_ID, TransactionType.CREDIT, TransactionSource.DONATION, "20.00",
                LocalDateTime.of(2025, 12, 15, 12, 0)));
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(dao);

        assertAmount("10.00", ledger.getAmountToSettle(USER_ID, YearMonth.of(2025, 11)));
    }

    @Test
    void getAmountToSettleUsesCreditsAccumulatedInPreviousMonths() throws Exception {
        FakeTransactionDao dao = new FakeTransactionDao();
        dao.transactions.add(transaction(USER_ID, TransactionType.CREDIT, TransactionSource.DONATION, "20.00",
                LocalDateTime.of(2025, 10, 15, 12, 0)));
        dao.transactions.add(transaction(USER_ID, TransactionType.DEBIT, TransactionSource.EQUIPMENT_USE, "10.00",
                LocalDateTime.of(2025, 11, 15, 12, 0)));
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(dao);

        assertAmount("0", ledger.getAmountToSettle(USER_ID, YearMonth.of(2025, 11)));
    }

    @Test
    void getAmountToSettleReturnsZeroForNonNegativeBalance() throws Exception {
        FakeTransactionDao dao = new FakeTransactionDao();
        dao.transactions.add(transaction(USER_ID, TransactionType.CREDIT, TransactionSource.DONATION, "10.00",
                LocalDateTime.of(2025, 11, 15, 12, 0)));
        dao.transactions.add(transaction(USER_ID, TransactionType.DEBIT, TransactionSource.EQUIPMENT_USE, "3.00",
                LocalDateTime.of(2025, 11, 20, 12, 0)));
        LedgerBusinessLogic ledger = new LedgerBusinessLogic(dao);

        assertAmount("0", ledger.getAmountToSettle(USER_ID, YearMonth.of(2025, 11)));
    }

    private static Transaction transaction(int userId, TransactionType type, TransactionSource source,
                                           String amount, LocalDateTime createdAt) {
        return new Transaction(0, userId, type, source,
                new BigDecimal(amount), null, createdAt);
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        BigDecimal expectedAmount = new BigDecimal(expected);
        assertEquals(0, expectedAmount.compareTo(actual),
                () -> "Expected " + expectedAmount + " but was " + actual);
    }

    private static class FakeTransactionDao implements TransactionDao {
        private final List<Transaction> transactions = new ArrayList<>();

        @Override
        public Transaction add(Transaction transaction) {
            transactions.add(transaction);
            return transaction;
        }

        @Override
        public Transaction findById(int transactionId) {
            return transactions.stream()
                    .filter(transaction -> transaction.transactionId() == transactionId)
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public List<Transaction> findByUser(int userId) {
            return transactions.stream()
                    .filter(transaction -> transaction.userId() == userId)
                    .toList();
        }

        @Override
        public List<Transaction> findByUserAndMonth(int userId, YearMonth month) {
            return findByUser(userId).stream()
                    .filter(transaction -> YearMonth.from(transaction.createdAt()).equals(month))
                    .toList();
        }
    }
}
