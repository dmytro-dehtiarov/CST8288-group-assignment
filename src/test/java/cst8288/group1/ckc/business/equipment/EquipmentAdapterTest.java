package cst8288.group1.ckc.business.equipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.business.maintenance.DiagnosticsSource;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentFaultRecord;
import java.lang.reflect.Field;
import java.util.Map;
import org.junit.jupiter.api.Test;

/** Tests the conversion from vendor readings to diagnostics records. */
class EquipmentAdapterTest {
    @Test
    void reportsNoFaultWhenVendorCodeIsZero() throws ReflectiveOperationException {
        EquipmentAdapter adapter = adapterWithFaultCode(EquipmentCategory.OVEN, 0);
        DiagnosticsSource source = adapter;

        EquipmentFaultRecord status = source.getStatus();

        assertFalse(status.hasFault());
        assertNull(status.faultDescription());
        assertEquals(status, source.getStatus());
    }

    @Test
    void reportsCategorySpecificDescriptionForEachFault() throws ReflectiveOperationException {
        Map<EquipmentCategory, String> descriptions = Map.of(
                EquipmentCategory.OVEN, "Oven Fan Failure.",
                EquipmentCategory.MIXER, "Mixer Motor Failure.",
                EquipmentCategory.DOUGH_SHEETER, "Roller Failure.",
                EquipmentCategory.PROOFER, "Heating Element Failure.",
                EquipmentCategory.COOLER, "Coolant Failure.");

        for (EquipmentCategory category : EquipmentCategory.values()) {
            EquipmentFaultRecord status = adapterWithFaultCode(category, 1).getStatus();
            assertTrue(status.hasFault(), category.toString());
            assertEquals(descriptions.get(category), status.faultDescription(), category.toString());
        }
    }

    @Test
    void treatsAnyNonzeroVendorCodeAsFault() throws ReflectiveOperationException {
        EquipmentFaultRecord status = adapterWithFaultCode(EquipmentCategory.OVEN, 2).getStatus();

        assertTrue(status.hasFault());
        assertEquals("Oven Fan Failure.", status.faultDescription());
    }

    private EquipmentAdapter adapterWithFaultCode(EquipmentCategory category, int code)
            throws ReflectiveOperationException {
        EquipmentAdapter adapter = new EquipmentAdapter(category);
        // The simulated sensor chooses randomly, so control its code for deterministic tests.
        Field sensorField = EquipmentAdapter.class.getDeclaredField("sensor");
        sensorField.setAccessible(true);
        EquipmentVendor sensor = (EquipmentVendor) sensorField.get(adapter);
        Field codeField = EquipmentVendor.class.getDeclaredField("faultCode");
        codeField.setAccessible(true);
        codeField.setInt(sensor, code);
        return adapter;
    }
}
