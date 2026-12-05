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
import cst8288.group1.ckc.transferobjects.equipment.EquipmentStatusLineDTO;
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
                () -> logic.registerEquipment("OVN-1", "Make", "Model", EquipmentCategory.OVEN, BigDecimal.ONE, 100));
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

    @Test
    void rejectsInvalidRegistrationFieldsBeforeLookup() {
        RecordingEquipmentDAO dao = new RecordingEquipmentDAO();
        EquipmentBusinessLogic logic = new EquipmentBusinessLogic(dao, null, null, null, null);

        assertEquals("Asset tag is required", assertThrows(ValidationException.class,
                () -> logic.registerEquipment(null, "Make", "Model", EquipmentCategory.OVEN, BigDecimal.ONE, 100)).getMessage());
        assertEquals("Asset tag is required", assertThrows(ValidationException.class,
                () -> logic.registerEquipment(" ", "Make", "Model", EquipmentCategory.OVEN, BigDecimal.ONE, 100)).getMessage());
        assertEquals("Make is required", assertThrows(ValidationException.class,
                () -> logic.registerEquipment("A", null, "Model", EquipmentCategory.OVEN, BigDecimal.ONE, 100)).getMessage());
        assertEquals("Make is required", assertThrows(ValidationException.class,
                () -> logic.registerEquipment("A", " ", "Model", EquipmentCategory.OVEN, BigDecimal.ONE, 100)).getMessage());
        assertEquals("Model is required", assertThrows(ValidationException.class,
                () -> logic.registerEquipment("A", "Make", null, EquipmentCategory.OVEN, BigDecimal.ONE, 100)).getMessage());
        assertEquals("Model is required", assertThrows(ValidationException.class,
                () -> logic.registerEquipment("A", "Make", " ", EquipmentCategory.OVEN, BigDecimal.ONE, 100)).getMessage());
        assertEquals("Category is required", assertThrows(ValidationException.class,
                () -> logic.registerEquipment("A", "Make", "Model", null, BigDecimal.ONE, 100)).getMessage());
        assertEquals("Credit rate per hour is required", assertThrows(ValidationException.class,
                () -> logic.registerEquipment("A", "Make", "Model", EquipmentCategory.OVEN, null, 100)).getMessage());
        assertThrows(ValidationException.class,
                () -> logic.registerEquipment("A", "Make", "Model", EquipmentCategory.OVEN, BigDecimal.ONE, 0));
        assertThrows(ValidationException.class,
                () -> logic.registerEquipment("A", "Make", "Model", EquipmentCategory.OVEN, BigDecimal.ZERO, 100));
        assertNull(dao.lookedUpTag);
        assertNull(dao.saved);
    }

    @Test
    void statusReportReturnsDaoResultsAndPropagatesFailures() throws Exception {
        RecordingEquipmentDAO dao = new RecordingEquipmentDAO();
        EquipmentStatusLineDTO line = new EquipmentStatusLineDTO();
        dao.report = List.of(line);
        EquipmentBusinessLogic logic = new EquipmentBusinessLogic(dao, null, null, null, null);

        assertEquals(List.of(line), logic.getStatusReport());
        dao.failReport = true;
        assertEquals("Report failed", assertThrows(DaoException.class, logic::getStatusReport).getMessage());
    }

    private static class RecordingEquipmentDAO implements EquipmentDAO {
        @Override
        public List<EquipmentStatusLineDTO> getStatusReport() throws DaoException {
            if (failReport) throw new DaoException("Report failed");
            return report;
        }

        List<EquipmentStatusLineDTO> report = List.of();
        boolean failReport;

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
