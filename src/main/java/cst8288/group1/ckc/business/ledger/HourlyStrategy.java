package cst8288.group1.ckc.business.ledger;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;
import java.math.BigDecimal;

/**
 * Amount = minutes × the caller's rate per hour / 60. Used for equipment use;
 * the caller passes the equipment's credit rate per hour.
 *
 * @author Dmytro Dehtiarov
 */
public class HourlyStrategy extends BaseStrategy {

    /**
     * @param type debit for equipment use
     */
    public HourlyStrategy(TransactionType type) {
        super(type);
    }

    /**
     * @param minutes     the time used in minutes, already checked to be more than 0
     * @param ratePerHour the equipment's credit rate per hour
     * @return the amount for the minutes, not rounded
     * @throws ValidationException if the rate is missing or not positive
     */
    @Override
    public BigDecimal amount(BigDecimal minutes, BigDecimal ratePerHour) throws ValidationException {
        return perHour(minutes, requireRate(ratePerHour));
    }
}