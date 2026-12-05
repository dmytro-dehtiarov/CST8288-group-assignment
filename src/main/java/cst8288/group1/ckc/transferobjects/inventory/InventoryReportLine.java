package cst8288.group1.ckc.transferobjects.inventory;

import cst8288.group1.ckc.transferobjects.enums.ConsumableUnit;
import java.math.BigDecimal;
import java.util.Objects;

/**
 * Data Transfer Object representing a single row in the co-op inventory report,
 * combining consumable metadata with computed stock and consumption metrics.
 *
 * @author Sam Corbett
 */
public class InventoryReportLine {

    private Integer consumableId;
    private String name;
    private ConsumableUnit unit;
    private BigDecimal currentStock;
    private BigDecimal reorderLevel;
    private BigDecimal creditValuePerUnit;
    private BigDecimal consumptionRate;
    private BigDecimal projectedDaysUntilDepletion;
    private boolean belowReorderLevel;

    /**
     * Default constructor for {@code InventoryReportLine}.
     */
    public InventoryReportLine() {}

    /**
     * Constructs an {@code InventoryReportLine} with computed inventory metrics.
     *
     * @param consumableId                consumable ID
     * @param name                        consumable name
     * @param unit                        unit of measurement
     * @param currentStock                computed stock on hand
     * @param reorderLevel                reorder threshold
     * @param creditValuePerUnit        credit value per unit
     * @param consumptionRate             computed consumption rate per day
     * @param projectedDaysUntilDepletion estimated days until stock depletes, or {@code null} if rate is 0
     */
    public InventoryReportLine(Integer consumableId, String name, ConsumableUnit unit,
                               BigDecimal currentStock, BigDecimal reorderLevel,
                               BigDecimal creditValuePerUnit, BigDecimal consumptionRate,
                               BigDecimal projectedDaysUntilDepletion) {
        this.consumableId = consumableId;
        this.name = name;
        this.unit = unit;
        this.currentStock = currentStock;
        this.reorderLevel = reorderLevel;
        this.creditValuePerUnit = creditValuePerUnit;
        this.consumptionRate = consumptionRate;
        this.projectedDaysUntilDepletion = projectedDaysUntilDepletion;
        this.belowReorderLevel = currentStock != null && reorderLevel != null
                && currentStock.compareTo(reorderLevel) < 0;
    }

    /**
     * Gets the consumable ID.
     *
     * @return the consumable ID
     */
    public Integer getConsumableId() {
        return consumableId;
    }

    /**
     * Sets the consumable ID.
     *
     * @param consumableId the consumable ID to set
     */
    public void setConsumableId(Integer consumableId) {
        this.consumableId = consumableId;
    }

    /**
     * Gets the consumable name.
     *
     * @return the consumable name
     */
    public String getName() {
        return name;
    }

    /**
     * Sets the consumable name.
     *
     * @param name the consumable name to set
     */
    public void setName(String name) {
        this.name = name;
    }

    /**
     * Gets the consumable's unit of measurement.
     *
     * @return the unit of measurement
     */
    public ConsumableUnit getUnit() {
        return unit;
    }

    /**
     * Sets the consumable's unit of measurement.
     *
     * @param unit the unit of measurement to set
     */
    public void setUnit(ConsumableUnit unit) {
        this.unit = unit;
    }

    /**
     * Gets the computed current stock level.
     *
     * @return the computed current stock level
     */
    public BigDecimal getCurrentStock() {
        return currentStock;
    }

    /**
     * Sets the computed current stock level.
     *
     * @param currentStock the computed current stock level to set
     */
    public void setCurrentStock(BigDecimal currentStock) {
        this.currentStock = currentStock;
    }

    /**
     * Gets the reorder level.
     *
     * @return the reorder level
     */
    public BigDecimal getReorderLevel() {
        return reorderLevel;
    }

    /**
     * Sets the reorder level.
     *
     * @param reorderLevel the reorder level to set
     */
    public void setReorderLevel(BigDecimal reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    /**
     * Gets the credit value per unit.
     *
     * @return the credit value per unit
     */
    public BigDecimal getCreditValuePerUnit() {
        return creditValuePerUnit;
    }

    /**
     * Sets the credit value per unit.
     *
     * @param creditValuePerUnit the credit value per unit to set
     */
    public void setCreditValuePerUnit(BigDecimal creditValuePerUnit) {
        this.creditValuePerUnit = creditValuePerUnit;
    }

    /**
     * Gets the computed daily consumption rate.
     *
     * @return the computed consumption rate
     */
    public BigDecimal getConsumptionRate() {
        return consumptionRate;
    }

    /**
     * Sets the computed daily consumption rate.
     *
     * @param consumptionRate the computed consumption rate to set
     */
    public void setConsumptionRate(BigDecimal consumptionRate) {
        this.consumptionRate = consumptionRate;
    }

    /**
     * Gets the projected days until depletion.
     *
     * @return projected days until depletion, or {@code null} if not applicable
     */
    public BigDecimal getProjectedDaysUntilDepletion() {
        return projectedDaysUntilDepletion;
    }

    /**
     * Sets the projected days until depletion.
     *
     * @param projectedDaysUntilDepletion projected days until depletion to set
     */
    public void setProjectedDaysUntilDepletion(BigDecimal projectedDaysUntilDepletion) {
        this.projectedDaysUntilDepletion = projectedDaysUntilDepletion;
    }

    /**
     * Returns whether current stock is strictly below the reorder level.
     *
     * @return {@code true} if current stock is below {@code reorderLevel}
     */
    public boolean isBelowReorderLevel() {
        return belowReorderLevel;
    }

    /**
     * Sets whether current stock is below the reorder level.
     *
     * @param belowReorderLevel {@code true} if below reorder level
     */
    public void setBelowReorderLevel(boolean belowReorderLevel) {
        this.belowReorderLevel = belowReorderLevel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof InventoryReportLine other)) return false;
        return Objects.equals(consumableId, other.consumableId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(consumableId);
    }

    @Override
    public String toString() {
        return "InventoryReportLine{"
                + "consumableId=" + consumableId
                + ", name='" + name + '\''
                + ", unit=" + unit
                + ", currentStock=" + currentStock
                + ", reorderLevel=" + reorderLevel
                + ", creditValuePerUnit=" + creditValuePerUnit
                + ", consumptionRate=" + consumptionRate
                + ", projectedDaysUntilDepletion=" + projectedDaysUntilDepletion
                + ", belowReorderLevel=" + belowReorderLevel
                + '}';
    }
}