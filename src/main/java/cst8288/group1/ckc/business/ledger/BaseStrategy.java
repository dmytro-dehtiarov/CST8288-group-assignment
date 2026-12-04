package cst8288.group1.ckc.business.ledger;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;

import java.math.BigDecimal;
import java.math.MathContext;
import java.util.Objects;

/**
 * Holds the transaction type and the shared helpers for all amount strategies.
 * Strategies return the exact amount; the ledger rounds it to 2 decimals once.
 *
 * @author Dmytro Dehtiarov
 */
abstract class BaseStrategy implements CreditStrategy {

    private static final BigDecimal MINUTES_PER_HOUR = new BigDecimal("60");

    private final TransactionType type;

    /**
     * Creates a strategy that produces the given transaction type.
     *
     * @param type credit or debit
     */
    protected BaseStrategy(TransactionType type) {
        this.type = Objects.requireNonNull(type, "type");
    }

    @Override
    public TransactionType type() {
        return type;
    }

    /**
     * Checks a rate the caller must pass.
     *
     * @param unitRate the rate from the caller
     * @return the same rate
     * @throws ValidationException if the rate is missing or not positive
     */
    protected static BigDecimal requireRate(BigDecimal unitRate) throws ValidationException {
        if (unitRate == null) {
            throw new ValidationException("Unit rate is required");
        }
        if (unitRate.signum() <= 0) {
            throw new ValidationException("Unit rate must be more than 0");
        }
        return unitRate;
    }

    /**
     * Turns minutes and an hourly rate into an amount.
     *
     * @param minutes     the time in minutes
     * @param ratePerHour the rate per hour
     * @return the exact amount, not rounded
     */
    protected static BigDecimal perHour(BigDecimal minutes, BigDecimal ratePerHour) {
        // I multiply first and divide last, so no rounding happens before the ledger rounds
        return minutes.multiply(ratePerHour).divide(MINUTES_PER_HOUR, MathContext.DECIMAL64);
    }
}
