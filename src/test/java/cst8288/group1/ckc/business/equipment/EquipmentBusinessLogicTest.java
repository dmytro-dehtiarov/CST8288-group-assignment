package cst8288.group1.ckc.business.equipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.equipment.EquipmentDAO;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Tests registration and its asset tag check. */
class EquipmentBusinessLogicTest {
    @Test
    void rejectsDuplicateBeforeBuildingOrSaving() {
        RecordingEquipmentDAO dao = new RecordingEquipmentDAO();
        dao.existing = new EquipmentDTO();
        EquipmentBusinessLogic logic = new EquipmentBusinessLogic(dao, null, null, null, null);

        ValidationException error = assertThrows(ValidationException.class,
                () -> logic.registerEquipment("OVN-1", null, "Model", EquipmentCategory.OVEN, BigDecimal.ONE, 100));
        assertEquals("Asset tag is already in use", error.getMessage());
        assertEquals("OVN-1", dao.lookedUpTag);
        assertNull(dao.saved);
    }

    @Test
    void savesEquipmentWhenAssetTagIsAvailable() throws ValidationException, DaoException {
        RecordingEquipmentDAO dao = new RecordingEquipmentDAO();
        EquipmentBusinessLogic logic = new EquipmentBusinessLogic(dao, null, null, null, null);

        logic.registerEquipment("OVN-1", "Make", "Model", EquipmentCategory.OVEN, BigDecimal.ONE, 100);
        assertEquals("OVN-1", dao.lookedUpTag);
        assertEquals("OVN-1", dao.saved.getAssetTag());
    }

    @Test
    void propagatesLookupFailureWithoutSaving() {
        RecordingEquipmentDAO dao = new RecordingEquipmentDAO();
        dao.failLookup = true;
        EquipmentBusinessLogic logic = new EquipmentBusinessLogic(dao, null, null, null, null);
        assertThrows(DaoException.class,
                () -> logic.registerEquipment("OVN-1", "Make", "Model", EquipmentCategory.OVEN, BigDecimal.ONE, 100));
        assertNull(dao.saved);
    }

    private static class RecordingEquipmentDAO implements EquipmentDAO {
        EquipmentDTO existing;
        EquipmentDTO saved;
        String lookedUpTag;
        boolean failLookup;

        @Override
        public EquipmentDTO getEquipmentByAssetTag(String assetTag) throws DaoException {
            lookedUpTag = assetTag;
            if (failLookup) {
                throw new DaoException("Lookup failed");
            }
            return existing;
        }

        @Override
        public int createEquipment(EquipmentDTO equipment) { saved = equipment; return 1; }
        @Override
        public List<EquipmentDTO> getAllEquipment() { throw new UnsupportedOperationException(); }
        @Override
        public EquipmentDTO getEquipmentById(int id) { throw new UnsupportedOperationException(); }
        @Override
        public void updateStatus(int id, EquipmentStatus status) { throw new UnsupportedOperationException(); }
        @Override
        public void markServiced(int id, LocalDateTime time) { throw new UnsupportedOperationException(); }
    }
}
