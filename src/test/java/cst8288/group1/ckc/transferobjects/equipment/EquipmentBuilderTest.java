package cst8288.group1.ckc.transferobjects.equipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/** Unit tests for {@link EquipmentDTO.Builder}. */
class EquipmentBuilderTest {

    @Test
    void buildsEquipmentFromRegistrationDetails() throws ValidationException {
        EquipmentDTO equipment = new EquipmentDTO.Builder()
                .assetTag("OVEN-001")
                .make("Example Make")
                .model("Example Model")
                .category(EquipmentCategory.OVEN)
                .creditRatePerHour(new BigDecimal("2.5"))
                .maintenanceThresholdHours(500)
                .build();

        assertEquals("OVEN-001", equipment.getAssetTag());
        assertEquals("Example Make", equipment.getMake());
        assertEquals("Example Model", equipment.getModel());
        assertEquals(EquipmentCategory.OVEN, equipment.getCategory());
        assertEquals(new BigDecimal("2.5"), equipment.getCreditRatePerHour());
        assertEquals(500, equipment.getMaintenanceThresholdHours());
        assertEquals(0, equipment.getEquipmentId());
        assertNull(equipment.getStatus());
        assertNull(equipment.getLastMaintenanceAt());
        assertNull(equipment.getCreatedAt());
    }
    @Test
    void acceptsExplicitZeroForNumericFields() throws ValidationException {
        EquipmentDTO equipment = completeBuilder().creditRatePerHour(BigDecimal.ZERO).maintenanceThresholdHours(0).build();
        assertEquals(BigDecimal.ZERO, equipment.getCreditRatePerHour());
        assertEquals(0, equipment.getMaintenanceThresholdHours());
    }

    private EquipmentDTO.Builder completeBuilder() {
        return new EquipmentDTO.Builder().assetTag("A").make("M").model("M")
                .category(EquipmentCategory.OVEN).creditRatePerHour(BigDecimal.ONE).maintenanceThresholdHours(1);
    }
}
