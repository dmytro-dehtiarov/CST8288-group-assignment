package cst8288.group1.ckc.business.equipment;

import static org.junit.jupiter.api.Assertions.*;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.maintenance.MaintenanceMonitor;
import cst8288.group1.ckc.business.training.TrainingBusinessLogic;
import cst8288.group1.ckc.dataaccess.equipment.EquipmentDAO;
import cst8288.group1.ckc.dataaccess.equipment.UsageSessionDAO;
import cst8288.group1.ckc.transferobjects.enums.AlertReason;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import cst8288.group1.ckc.transferobjects.equipment.UsageSessionDTO;
import cst8288.group1.ckc.transferobjects.maintenance.MaintenanceAlert;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

class EquipmentCheckInTest {
    @Test
    void savesSessionWhenMonitorReturnsWearWarning() throws Exception {
        FakeEquipment equipment = new FakeEquipment();
        FakeSessions sessions = new FakeSessions();
        EquipmentBusinessLogic logic = logic(equipment, sessions, false);
        UsageSessionDTO result = logic.checkIn(7, 4);
        assertSame(sessions.saved, result);
        assertEquals(42, result.getSessionId());
        assertEquals(4, result.getEquipmentId());
        assertEquals(7, result.getUserId());
        assertNotNull(result.getCheckInAt());
        assertNull(result.getCheckOutAt());
        assertEquals(EquipmentStatus.IN_USE, equipment.item.getStatus());
    }

    @Test
    void diagnosticAlertStopsSessionCreation() {
        FakeEquipment equipment = new FakeEquipment();
        FakeSessions sessions = new FakeSessions();
        EquipmentBusinessLogic logic = logic(equipment, sessions, true);
        assertThrows(ValidationException.class, () -> logic.checkIn(7, 4));
        assertNull(sessions.saved);
        assertEquals(EquipmentStatus.DOWN_FOR_MAINTENANCE, equipment.item.getStatus());
    }

    private EquipmentBusinessLogic logic(FakeEquipment equipment, FakeSessions sessions, boolean fault) {
        MaintenanceMonitor monitor = new MaintenanceMonitor() {
            @Override
            public List<MaintenanceAlert> checkEquipment(int id, double hours, int threshold, String details) {
                assertEquals(EquipmentStatus.IN_USE, equipment.item.getStatus());
                assertEquals(2.5, hours);
                MaintenanceAlert alert = new MaintenanceAlert();
                if (fault) {
                    equipment.item.setStatus(EquipmentStatus.DOWN_FOR_MAINTENANCE);
                }
                alert.setReason(fault ? AlertReason.DIAGNOSTIC : AlertReason.WEAR);
                return List.of(alert);
            }
        };
        return new EquipmentBusinessLogic(equipment, sessions, null,
                new TrainingBusinessLogic(null, null, null), monitor);
    }

    private static class FakeEquipment implements EquipmentDAO {
        EquipmentDTO item = new EquipmentDTO();
        FakeEquipment() {
            item.setCategory(EquipmentCategory.OVEN);
            item.setStatus(EquipmentStatus.AVAILABLE);
            item.setMaintenanceThresholdHours(100);
        }
        public EquipmentDTO getEquipmentById(int id) { return item; }
        public void updateStatus(int id, EquipmentStatus status) { item.setStatus(status); }
        public int createEquipment(EquipmentDTO e) { throw new UnsupportedOperationException(); }
        public List<EquipmentDTO> getAllEquipment() { throw new UnsupportedOperationException(); }
        public EquipmentDTO getEquipmentByAssetTag(String tag) { throw new UnsupportedOperationException(); }
        public void markServiced(int id, LocalDateTime time) { throw new UnsupportedOperationException(); }
    }

    private static class FakeSessions implements UsageSessionDAO {
        UsageSessionDTO saved;
        public double getUsageHoursSince(int id, LocalDateTime since) { return 2.5; }
        public int insertSession(UsageSessionDTO session) { saved = session; return 42; }
        public UsageSessionDTO findActiveSessionByEquipment(int id) { return null; }
        public void updateSession(UsageSessionDTO session) { throw new UnsupportedOperationException(); }
        public List<UsageSessionDTO> findAllActiveSessions() { throw new UnsupportedOperationException(); }
        public List<UsageSessionDTO> findActiveSessionByUserId(int id) { throw new UnsupportedOperationException(); }
    }
}
