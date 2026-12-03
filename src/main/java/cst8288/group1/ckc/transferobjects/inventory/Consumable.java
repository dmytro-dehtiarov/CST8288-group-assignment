package cst8288.group1.ckc.transferobjects.inventory;

import cst8288.group1.ckc.transferobjects.enums.ConsumableUnit;
import java.util.Objects;

/**
 * Data Transfer Object representing a shared ingredient or consumable item
 * in the Community Kitchen Co-op. Maps to the {@code consumables} table.
 *
 * @author Sam Corbett
 */
public class Consumable {

    private Integer consumableId;
    private String name;
    private ConsumableUnit unit;
    private long creditValuePerUnit;
    private long reorderLevel;

    /**
     * Default constructor for {@code Consumable}.
     */
    public Consumable() {
    }

    /**
     * Constructs a new {@code Consumable} prior to persistence.
     *
     * @param name               consumable item name
     * @param unit               measurement unit
     * @param creditValuePerUnit credit value per unit donated or used
     * @param reorderLevel       stock threshold for restocking attention
     */
    public Consumable(String name, ConsumableUnit unit, long creditValuePerUnit, long reorderLevel) {
        this.name = name;
        this.unit = unit;
        this.creditValuePerUnit = creditValuePerUnit;
        this.reorderLevel = reorderLevel;
    }

    /**
     * Constructs a fully populated {@code Consumable} retrieved from persistence.
     *
     * @param consumableId       database primary key
     * @param name               consumable item name
     * @param unit               measurement unit
     * @param creditValuePerUnit credit value per unit donated or used
     * @param reorderLevel       stock threshold for restocking attention
     */
    public Consumable(Integer consumableId, String name, ConsumableUnit unit,
                      long creditValuePerUnit, long reorderLevel) {
        this(name, unit, creditValuePerUnit, reorderLevel);
        this.consumableId = consumableId;
    }

    /**
     * This gets the consumable's ID
     * @return the consumable ID, or {@code null} if not yet persisted 
     */
    public Integer getConsumableId() {
        return consumableId;
    }

    /**
     * This sets the consumable's ID
     * @param consumableId the consumable ID to set 
     */
    public void setConsumableId(Integer consumableId) {
        this.consumableId = consumableId;
    }

    /**
     * This gets the consumable's name
     * @return the consumable name 
     */
    public String getName() {
        return name;
    }

    /** 
     * This sets the consumable's ID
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
     * This gets a value of credit per unit
     * @return the credit value per unit 
     */
    public long getCreditValuePerUnit() {
        return creditValuePerUnit;
    }

    /** 
     * This gets a value of credit per unit
     * @param creditValuePerUnit the credit value per unit to set 
     */
    public void setCreditValuePerUnit(long creditValuePerUnit) {
        this.creditValuePerUnit = creditValuePerUnit;
    }

    /** 
     * This gets a threshold of a reorder level
     * @return the reorder level threshold 
     */
    public long getReorderLevel() {
        return reorderLevel;
    }

    /**
     * This gets a threshold of a reorder level
     * @param reorderLevel the reorder level threshold to set
     */
    public void setReorderLevel(long reorderLevel) {
        this.reorderLevel = reorderLevel;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Consumable other)) return false;
        return Objects.equals(consumableId, other.consumableId) && Objects.equals(name, other.name);
    }

    @Override
    public int hashCode() {
        return Objects.hash(consumableId, name);
    }

    @Override
    public String toString() {
        return "Consumable{"
                + "consumableId=" + consumableId
                + ", name='" + name + '\''
                + ", unit=" + unit
                + ", creditValuePerUnit=" + creditValuePerUnit
                + ", reorderLevel=" + reorderLevel
                + '}';
    }
}
