package cst8288.group1.ckc.business.ledger;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;

import java.math.BigDecimal;

/**
 * Defines how an activity is recorded in the ledger by selecting its transaction type and
 * calculating its amount from the activity's units and, when applicable, a unit rate.
 *
 * @author Dmytro Dehtiarov
 */
public interface CreditStrategy {

    /**
     * Returns the transaction type produced by this strategy.
     *
     * @return the credit, debit, or payment type
     */
    TransactionType type();

    /**
     * Calculates the transaction amount from the supplied units and rate.
     *
     * @param units quantity or minutes, already checked to be more than 0 by the ledger
     * @param unitRate value per unit, or {@code null} if the strategy does not require a rate
     * @return the exact amount, not rounded; the ledger rounds it to 2 decimals
     * @throws ValidationException if the supplied rate is invalid
     */
    BigDecimal amount(BigDecimal units, BigDecimal unitRate) throws ValidationException;
}
