package cst8288.group1.ckc.business.ledger;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;
import java.math.BigDecimal;

/**
 * Amount = quantity × value per unit. Used for donations and consumable use;
 * the caller passes the consumable's credit value per unit.
 *
 * @author Dmytro Dehtiarov
 */
public class PerUnitStrategy extends BaseStrategy {

    /**
     * @param type credit for donations, debit for consumable use
     */
    public PerUnitStrategy(TransactionType type) {
        super(type);
    }

    /**
     * @param quantity     the quantity, already checked to be more than 0
     * @param valuePerUnit the consumable's credit value per unit
     * @return quantity × valuePerUnit, not rounded
     * @throws ValidationException if the value per unit is missing or not positive
     */
    @Override
    public BigDecimal amount(BigDecimal quantity, BigDecimal valuePerUnit) throws ValidationException {
        return quantity.multiply(requireRate(valuePerUnit));
    }
}
