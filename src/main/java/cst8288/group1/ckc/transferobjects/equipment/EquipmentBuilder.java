package cst8288.group1.ckc.transferobjects.equipment;

import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import java.math.BigDecimal;

/** Builds an equipment transfer object from registration details. */
public class EquipmentBuilder {
    private String assetTag;
    private String make;
    private String model;
    private EquipmentCategory category;
    private double creditRatePerHour;
    private int maintenanceThresholdHours;

    /** @param assetTag the equipment asset tag
     * @return this builder
     */
    public EquipmentBuilder assetTag(String assetTag) {
        this.assetTag = assetTag;
        return this;
    }

    /** @param make the equipment make
     * @return this builder
     */
    public EquipmentBuilder make(String make) {
        this.make = make;
        return this;
    }

    /** @param model the equipment model
     * @return this builder
     */
    public EquipmentBuilder model(String model) {
        this.model = model;
        return this;
    }

    /** @param category the equipment category
     * @return this builder
     */
    public EquipmentBuilder category(EquipmentCategory category) {
        this.category = category;
        return this;
    }

    /** @param creditRatePerHour the hourly credit rate
     * @return this builder
     */
    public EquipmentBuilder creditRatePerHour(double creditRatePerHour) {
        this.creditRatePerHour = creditRatePerHour;
        return this;
    }

    /** @param maintenanceThresholdHours the maintenance threshold in hours
     * @return this builder
     */
    public EquipmentBuilder maintenanceThresholdHours(int maintenanceThresholdHours) {
        this.maintenanceThresholdHours = maintenanceThresholdHours;
        return this;
    }

    /**
     * Creates a new equipment transfer object with the supplied registration details.
     *
     * @return the new equipment transfer object
     */
    public EquipmentDTO build() {
        EquipmentDTO equipment = new EquipmentDTO();
        equipment.setAssetTag(assetTag);
        equipment.setMake(make);
        equipment.setModel(model);
        equipment.setCategory(category);
        equipment.setCreditRatePerHour(BigDecimal.valueOf(creditRatePerHour));
        equipment.setMaintenanceThresholdHours(maintenanceThresholdHours);
        return equipment;
    }
}
