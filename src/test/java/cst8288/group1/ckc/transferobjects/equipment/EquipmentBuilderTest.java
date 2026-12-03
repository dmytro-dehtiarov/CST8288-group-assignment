package cst8288.group1.ckc.transferobjects.equipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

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
    void rejectsMissingRegistrationFields() {
        assertEquals("Asset tag is required", assertThrows(ValidationException.class,
                () -> completeBuilder().assetTag(null).build()).getMessage());
        assertEquals("Asset tag is required", assertThrows(ValidationException.class,
                () -> completeBuilder().assetTag(" ").build()).getMessage());
        assertEquals("Make is required", assertThrows(ValidationException.class,
                () -> completeBuilder().make(null).build()).getMessage());
        assertEquals("Make is required", assertThrows(ValidationException.class,
                () -> completeBuilder().make(" ").build()).getMessage());
        assertEquals("Model is required", assertThrows(ValidationException.class,
                () -> completeBuilder().model(null).build()).getMessage());
        assertEquals("Model is required", assertThrows(ValidationException.class,
                () -> completeBuilder().model(" ").build()).getMessage());
        assertEquals("Category is required", assertThrows(ValidationException.class,
                () -> completeBuilder().category(null).build()).getMessage());
        assertEquals("Credit rate per hour is required", assertThrows(ValidationException.class,
                () -> new EquipmentDTO.Builder().assetTag("A").make("M").model("M")
                        .category(EquipmentCategory.OVEN).maintenanceThresholdHours(1).build()).getMessage());
        assertEquals("Maintenance threshold hours is required", assertThrows(ValidationException.class,
                () -> new EquipmentDTO.Builder().assetTag("A").make("M").model("M")
                        .category(EquipmentCategory.OVEN).creditRatePerHour(BigDecimal.ONE).build()).getMessage());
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
