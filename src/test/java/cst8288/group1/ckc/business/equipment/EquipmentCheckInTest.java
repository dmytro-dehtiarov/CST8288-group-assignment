package cst8288.group1.ckc.business.equipment;

import static org.junit.jupiter.api.Assertions.*;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.ledger.LedgerBusinessLogic;
import cst8288.group1.ckc.business.maintenance.MaintenanceMonitor;
import cst8288.group1.ckc.business.training.TrainingBusinessLogic;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.equipment.EquipmentDAO;
import cst8288.group1.ckc.dataaccess.equipment.UsageSessionDAO;
import cst8288.group1.ckc.dataaccess.ledger.TransactionDao;
import cst8288.group1.ckc.dataaccess.training.TrainingAttendanceDao;
import cst8288.group1.ckc.dataaccess.training.TrainingSessionDao;
import cst8288.group1.ckc.transferobjects.enums.AlertReason;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import cst8288.group1.ckc.transferobjects.equipment.UsageSessionDTO;
import cst8288.group1.ckc.transferobjects.ledger.Transaction;
import cst8288.group1.ckc.transferobjects.maintenance.MaintenanceAlert;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;

import cst8288.group1.ckc.transferobjects.training.TrainingAttendance;
import cst8288.group1.ckc.transferobjects.training.TrainingSession;
import org.junit.jupiter.api.Test;

class EquipmentCheckInTest {
    @Test
    void savesSessionWhenThereAreNoAlerts() throws Exception {
        FakeEquipment equipment = new FakeEquipment();
        FakeSessions sessions = new FakeSessions();
        EquipmentBusinessLogic logic = logic(equipment, sessions, null, true);
        LocalDateTime before = LocalDateTime.now();
        UsageSessionDTO result = logic.checkIn(7, 4);
        LocalDateTime after = LocalDateTime.now();
        assertSame(sessions.saved, result);
        assertEquals(42, result.getSessionId());
        assertFalse(result.getCheckInAt().isBefore(before));
        assertFalse(result.getCheckInAt().isAfter(after));
        assertEquals(EquipmentStatus.IN_USE, equipment.item.getStatus());
    }

    @Test
    void rejectsMissingEquipment() {
        FakeEquipment equipment = new FakeEquipment();
        equipment.item = null;
        FakeSessions sessions = new FakeSessions();
        ValidationException error = assertThrows(ValidationException.class,
                () -> logic(equipment, sessions, null, true).checkIn(7, 4));
        assertEquals("Equipment does not exist in the system.", error.getMessage());
        assertNull(sessions.saved);
    }

    @Test
    void rejectsEquipmentDownForMaintenance() {
        FakeEquipment equipment = new FakeEquipment();
        equipment.item.setStatus(EquipmentStatus.DOWN_FOR_MAINTENANCE);
        FakeSessions sessions = new FakeSessions();
        assertThrows(ValidationException.class,
                () -> logic(equipment, sessions, null, true).checkIn(7, 4));
        assertEquals(EquipmentStatus.DOWN_FOR_MAINTENANCE, equipment.item.getStatus());
        assertNull(sessions.saved);
    }

    @Test
    void rejectsEquipmentWithActiveSession() {
        FakeEquipment equipment = new FakeEquipment();
        FakeSessions sessions = new FakeSessions();
        sessions.active = new UsageSessionDTO();
        assertThrows(ValidationException.class,
                () -> logic(equipment, sessions, null, true).checkIn(7, 4));
        assertEquals(EquipmentStatus.AVAILABLE, equipment.item.getStatus());
        assertNull(sessions.saved);
    }

    @Test
    void rejectsUserWithoutTraining() {
        FakeEquipment equipment = new FakeEquipment();
        FakeSessions sessions = new FakeSessions();
        assertThrows(ValidationException.class,
                () -> logic(equipment, sessions, null, false).checkIn(7, 4));
        assertEquals(EquipmentStatus.AVAILABLE, equipment.item.getStatus());
        assertNull(sessions.saved);
    }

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
        return logic(equipment, sessions, fault ? AlertReason.DIAGNOSTIC : AlertReason.WEAR, true);
    }

    private EquipmentBusinessLogic logic(FakeEquipment equipment, FakeSessions sessions,
            AlertReason reason, boolean qualified) {
        MaintenanceMonitor monitor = new MaintenanceMonitor() {
            @Override
            public List<MaintenanceAlert> checkEquipment(int id, double hours, int threshold, String details) {
                assertEquals(EquipmentStatus.IN_USE, equipment.item.getStatus());
                assertEquals(2.5, hours);
                if (reason == null) return List.of();
                MaintenanceAlert alert = new MaintenanceAlert();
                if (reason == AlertReason.DIAGNOSTIC) {
                    equipment.item.setStatus(EquipmentStatus.DOWN_FOR_MAINTENANCE);
                }
                alert.setReason(reason);
                return List.of(alert);
            }
        };
        TrainingBusinessLogic training = new TrainingBusinessLogic(
                new UnusedSessionDao(),
                new UnusedAttendanceDao(),
                new LedgerBusinessLogic(new UnusedTransactionDao())) {
            @Override
            public boolean isQualified(int userId, EquipmentCategory category) throws DaoException {
                return qualified;
            }
        };
        return new EquipmentBusinessLogic(equipment, sessions, null,
                training, monitor);
    }

    private static class FakeEquipment implements EquipmentDAO {
        @Override
        public java.util.List<cst8288.group1.ckc.transferobjects.equipment.EquipmentStatusLineDTO> getStatusReport() {
            throw new UnsupportedOperationException("Not used by this test");
        }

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
        UsageSessionDTO active;
        public double getUsageHoursSince(int id, LocalDateTime since) { return 2.5; }
        public int insertSession(UsageSessionDTO session) { saved = session; return 42; }
        public UsageSessionDTO findActiveSessionByEquipment(int id) { return active; }
        public void updateSession(UsageSessionDTO session) { throw new UnsupportedOperationException(); }
        public List<UsageSessionDTO> findAllActiveSessions() { throw new UnsupportedOperationException(); }
        public List<UsageSessionDTO> findActiveSessionByUserId(int id) { throw new UnsupportedOperationException(); }
    }

    /** Gives the training fake DAOs it never calls, because it overrides isQualified. */
    private static final class UnusedSessionDao implements TrainingSessionDao {
        @Override public TrainingSession add(TrainingSession s) { throw new UnsupportedOperationException(); }
        @Override public TrainingSession findById(int id) { throw new UnsupportedOperationException(); }
        @Override public List<TrainingSession> findByTrainer(int id) { throw new UnsupportedOperationException(); }
        @Override public List<TrainingSession> findUpcoming(LocalDateTime from) { throw new UnsupportedOperationException(); }
    }

    private static final class UnusedAttendanceDao implements TrainingAttendanceDao {
        @Override public void add(TrainingAttendance a) { throw new UnsupportedOperationException(); }
        @Override public List<TrainingAttendance> findByTraining(int id) { throw new UnsupportedOperationException(); }
        @Override public boolean hasAttended(int userId, EquipmentCategory c) { throw new UnsupportedOperationException(); }
    }

    private static final class UnusedTransactionDao implements TransactionDao {
        @Override public Transaction add(Transaction t) { throw new UnsupportedOperationException(); }
        @Override public Transaction findById(int id) { throw new UnsupportedOperationException(); }
        @Override public List<Transaction> findByUser(int userId) { throw new UnsupportedOperationException(); }
        @Override public List<Transaction> findByUserAndMonth(int userId, YearMonth m) { throw new UnsupportedOperationException(); }
    }
}
