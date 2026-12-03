package cst8288.group1.ckc.transferobjects.inventory;

import cst8288.group1.ckc.transferobjects.enums.ConsumableUnit;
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
    private long currentStock;
    private long reorderLevel;
    private long creditValuePerUnit;
    private long consumptionRate;
    private Long projectedDaysUntilDepletion;

    /**
     * Default constructor for {@code InventoryReportLine}.
     */
    public InventoryReportLine() {
    }

    /**
     * Constructs an {@code InventoryReportLine} with computed inventory metrics.
     *
     * @param consumableId                consumable ID
     * @param name                        consumable name
     * @param unit                        unit of measurement
     * @param currentStock                computed stock on hand
     * @param reorderLevel                reorder threshold
     * @param creditValuePerUnit        credit value per unit
     * @param consumptionRate             computed consumption rate
     * @param projectedDaysUntilDepletion estimated days until stock depletes, or {@code null} if N/A
     */
    public InventoryReportLine(Integer consumableId, String name, ConsumableUnit unit,
                               long currentStock, long reorderLevel,
                               long creditValuePerUnit, long consumptionRate,
                               Long projectedDaysUntilDepletion) {
        this.consumableId = consumableId;
        this.name = name;
        this.unit = unit;
        this.currentStock = currentStock;
        this.reorderLevel = reorderLevel;
        this.creditValuePerUnit = creditValuePerUnit;
        this.consumptionRate = consumptionRate;
        this.projectedDaysUntilDepletion = projectedDaysUntilDepletion;
    }

    /** 
     * This gets the consumable ID
     * @return the consumable ID 
     */
    public Integer getConsumableId() {
        return consumableId;
    }

    /** 
     * This sets the consumable ID
     * @param consumableId the consumable ID to set 
     */
    public void setConsumableId(Integer consumableId) {
        this.consumableId = consumableId;
    }

    /** 
     * This gets the consumable name
     * @return the consumable name 
     */
    public String getName() {
        return name;
    }

    /** 
     * This sets the consumable name
     * @param name the consumable name to set 
     */
    public void setName(String name) {
        this.name = name;
    }

    /** 
     * This gets the consumable's unit of measurement
     * @return the unit of measurement 
     */
    public ConsumableUnit getUnit() {
        return unit;
    }

    /** 
     * This sets the consumable's unit of measurement
     * @param unit the unit of measurement to set 
     */
    public void setUnit(ConsumableUnit unit) {
        this.unit = unit;
    }

    /**
     * This gets the computed current stock level
     * @return the computed current stock level
     */
    public long getCurrentStock() {
        return currentStock;
    }

    /** 
     * This sets the computed current stock level
     * @param currentStock the computed current stock level to set 
     */
    public void setCurrentStock(long currentStock) {
        this.currentStock = currentStock;
    }

    /** 
     * This gets the reorder level
     * @return the reorder level 
     */
    public long getReorderLevel() {
        return reorderLevel;
    }

    /** 
     * This sets the reorder level
     * @param reorderLevel the reorder level to set 
     */
    public void setReorderLevel(long reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    /** 
     * This gets the credit value per unit
     * @return the credit value per unit 
     */
    public long getCreditValuePerUnit() {
        return creditValuePerUnit;
    }

    /** 
     * This sets the credit value per unit
     * @param creditValuePerUnit the credit value per unit to set 
     */
    public void setCreditValuePerUnit(long creditValuePerUnit) {
        this.creditValuePerUnit = creditValuePerUnit;
    }

    /** 
     * This gets the computed consumption rate
     * @return the computed consumption rate 
     */
    public long getConsumptionRate() {
        return consumptionRate;
    }

    /** 
     * This sets the computed consumption rate
     * @param consumptionRate the computed consumption rate to set 
     */
    public void setConsumptionRate(long consumptionRate) {
        this.consumptionRate = consumptionRate;
    }

    /** 
     * This gets a number of projected days until depletion
     * @return projected days until depletion, or {@code null} if not applicable 
     */
    public Long getProjectedDaysUntilDepletion() {
        return projectedDaysUntilDepletion;
    }

    /** 
     * This sets a number of projected days until depletion
     * @param projectedDaysUntilDepletion projected days until depletion to set 
     */
    public void setProjectedDaysUntilDepletion(Long projectedDaysUntilDepletion) {
        this.projectedDaysUntilDepletion = projectedDaysUntilDepletion;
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
                + '}';
    }
}