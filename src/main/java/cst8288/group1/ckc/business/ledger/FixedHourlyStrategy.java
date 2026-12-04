package cst8288.group1.ckc.business.ledger;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Amount = minutes × the ledger's own rate per hour / 60. Used for training and
 * maintenance; the caller passes only the minutes and a null rate.
 *
 * @author Dmytro Dehtiarov
 */
public class FixedHourlyStrategy extends BaseStrategy {

    private final BigDecimal hourlyRate;

    /**
     * @param type       credit for training and maintenance
     * @param hourlyRate the rate this strategy applies, must be more than 0
     * @throws IllegalArgumentException if the rate is not positive
     */
    public FixedHourlyStrategy(TransactionType type, BigDecimal hourlyRate) {
        super(type);
        Objects.requireNonNull(hourlyRate, "hourlyRate");
        // I check this here, at startup, because a bad rate is a coding mistake, not user input
        if (hourlyRate.signum() <= 0) {
            throw new IllegalArgumentException("Hourly rate must be more than 0");
        }
        this.hourlyRate = hourlyRate;
    }

    /**
     * @param minutes  the time worked in minutes, already checked to be more than 0
     * @param unitRate must be null, because this strategy uses its own rate
     * @return the amount for the minutes, not rounded
     * @throws ValidationException if the caller passes a rate
     */
    @Override
    public BigDecimal amount(BigDecimal minutes, BigDecimal unitRate) throws ValidationException {
        if (unitRate != null) {
            throw new ValidationException("Unit rate must be null, this strategy uses its own hourly rate");
        }
        return perHour(minutes, hourlyRate);
    }
}