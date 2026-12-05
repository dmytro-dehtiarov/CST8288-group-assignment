package cst8288.group1.ckc.business.maintenance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.dataaccess.equipment.EquipmentDAO;
import cst8288.group1.ckc.transferobjects.enums.AlertReason;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import cst8288.group1.ckc.transferobjects.maintenance.MaintenanceAlert;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for EquipmentStatusUpdater: only a DIAGNOSTIC alert takes the equipment out of
 * service. A fake equipment DAO records the status updates, so no database is used.
 *
 * @author Othman Slassi
 */
class EquipmentStatusUpdaterTest {

    private static final int EQUIPMENT_ID = 4;

    private FakeEquipmentDao equipmentDao;
    private EquipmentStatusUpdater updater;

    @BeforeEach
    void setUp() {
        equipmentDao = new FakeEquipmentDao();
        updater = new EquipmentStatusUpdater(equipmentDao);
    }

    @Test
    void constructorRejectsANullDao() {
        assertThrows(NullPointerException.class, () -> new EquipmentStatusUpdater(null));
    }

    @Test
    void diagnosticAlertTakesTheEquipmentDown() throws Exception {
        updater.onMaintenanceNeeded(alert(AlertReason.DIAGNOSTIC));

        assertEquals(List.of(EQUIPMENT_ID + "=" + EquipmentStatus.DOWN_FOR_MAINTENANCE),
                equipmentDao.statusUpdates);
    }

    @Test
    void wearAlertDoesNothing() throws Exception {
        updater.onMaintenanceNeeded(alert(AlertReason.WEAR));

        assertTrue(equipmentDao.statusUpdates.isEmpty());
    }

    @Test
    void monitorTakesTheEquipmentDownOnlyForAFault() throws Exception {
        MaintenanceMonitor monitor = new MaintenanceMonitor();
        monitor.addObserver(updater);

        monitor.checkEquipment(EQUIPMENT_ID, 600, 500, null);
        assertTrue(equipmentDao.statusUpdates.isEmpty());

        monitor.checkEquipment(EQUIPMENT_ID, 600, 500, "Overheating");
        assertEquals(List.of(EQUIPMENT_ID + "=" + EquipmentStatus.DOWN_FOR_MAINTENANCE),
                equipmentDao.statusUpdates);
    }

    /**
     * Returns an unsaved alert for EQUIPMENT_ID with the given reason.
     */
    private static MaintenanceAlert alert(AlertReason reason) {
        MaintenanceAlert alert = new MaintenanceAlert();
        alert.setEquipmentId(EQUIPMENT_ID);
        alert.setReason(reason);
        alert.setDetails("Test alert");
        alert.setCreatedAt(LocalDateTime.now());
        return alert;
    }

    /**
     * Equipment DAO that records each status update as "equipmentId=status".
     */
    private static final class FakeEquipmentDao implements EquipmentDAO {
        @Override
        public java.util.List<cst8288.group1.ckc.transferobjects.equipment.EquipmentStatusLineDTO> getStatusReport() {
            throw new UnsupportedOperationException("Not used by this test");
        }

        private final List<String> statusUpdates = new ArrayList<>();

        @Override
        public void updateStatus(int equipmentId, EquipmentStatus status) {
            statusUpdates.add(equipmentId + "=" + status);
        }

        @Override
        public int createEquipment(EquipmentDTO equipment) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<EquipmentDTO> getAllEquipment() {
            throw new UnsupportedOperationException();
        }

        @Override
        public EquipmentDTO getEquipmentById(int equipmentId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public EquipmentDTO getEquipmentByAssetTag(String assetTag) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void markServiced(int id, LocalDateTime serviceTime) {
            throw new UnsupportedOperationException();
        }
    }
}
