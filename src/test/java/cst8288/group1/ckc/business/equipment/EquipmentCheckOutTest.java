package cst8288.group1.ckc.business.equipment;

import static org.junit.jupiter.api.Assertions.*;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.ledger.LedgerBusinessLogic;
import cst8288.group1.ckc.business.maintenance.MaintenanceMonitor;
import cst8288.group1.ckc.dataaccess.equipment.EquipmentDAO;
import cst8288.group1.ckc.dataaccess.equipment.UsageSessionDAO;
import cst8288.group1.ckc.dataaccess.ledger.TransactionDao;
import cst8288.group1.ckc.transferobjects.enums.AlertReason;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.enums.TransactionSource;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import cst8288.group1.ckc.transferobjects.equipment.UsageSessionDTO;
import cst8288.group1.ckc.transferobjects.ledger.Transaction;
import cst8288.group1.ckc.transferobjects.maintenance.MaintenanceAlert;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;

class EquipmentCheckOutTest {
    @Test
    void closesSessionAndRecordsUsageWithWearWarning() throws Exception {
        Fixture f = new Fixture(AlertReason.WEAR);
        f.logic.checkOut(7, 42);
        assertNotNull(f.sessions.saved.getCheckOutAt());
        assertEquals(EquipmentStatus.AVAILABLE, f.equipment.item.getStatus());
        assertEquals(7, f.ledger.userId);
        assertEquals(TransactionSource.EQUIPMENT_USE, f.ledger.source);
        assertTrue(f.ledger.minutes.compareTo(BigDecimal.ZERO) > 0);
        assertEquals(new BigDecimal("3.50"), f.ledger.rate);
        assertEquals("Session 42: OVEN-1", f.ledger.description);
    }

    @Test
    void diagnosticFaultClosesSessionAndLeavesEquipmentDown() throws Exception {
        Fixture f = new Fixture(AlertReason.DIAGNOSTIC);
        f.logic.checkOut(7, 42);
        assertNotNull(f.sessions.saved.getCheckOutAt());
        assertEquals(EquipmentStatus.DOWN_FOR_MAINTENANCE, f.equipment.item.getStatus());
        assertEquals(TransactionSource.EQUIPMENT_USE, f.ledger.source);
    }

    @Test
    void doesNotMakeAlreadyDownEquipmentAvailable() throws Exception {
        Fixture f = new Fixture(null);
        f.equipment.item.setStatus(EquipmentStatus.DOWN_FOR_MAINTENANCE);
        f.logic.checkOut(7, 42);
        assertEquals(EquipmentStatus.DOWN_FOR_MAINTENANCE, f.equipment.item.getStatus());
    }

    @Test
    void rejectsSessionNotOwnedByUserOrAlreadyClosed() {
        Fixture f = new Fixture(null);
        assertThrows(ValidationException.class, () -> f.logic.checkOut(8, 42));
        assertThrows(ValidationException.class, () -> f.logic.checkOut(7, 43));
        assertNull(f.sessions.saved);
        assertEquals(EquipmentStatus.IN_USE, f.equipment.item.getStatus());
        assertNull(f.ledger.source);
    }

    private static class Fixture {
        final FakeEquipment equipment = new FakeEquipment();
        final FakeSessions sessions = new FakeSessions();
        final FakeLedger ledger = new FakeLedger();
        final EquipmentBusinessLogic logic;
        Fixture(AlertReason reason) {
            MaintenanceMonitor monitor = new MaintenanceMonitor() {
                @Override
                public List<MaintenanceAlert> checkEquipment(int id, double hours, int threshold, String details) {
                    assertNotNull(sessions.saved.getCheckOutAt());
                    assertEquals(4, id);
                    assertEquals(2.5, hours);
                    assertEquals(100, threshold);
                    if (reason == null) return List.of();
                    if (reason == AlertReason.DIAGNOSTIC) {
                        equipment.item.setStatus(EquipmentStatus.DOWN_FOR_MAINTENANCE);
                    }
                    MaintenanceAlert alert = new MaintenanceAlert();
                    alert.setReason(reason);
                    return List.of(alert);
                }
            };
            logic = new EquipmentBusinessLogic(equipment, sessions, ledger, null, monitor);
        }
    }

    private static class FakeEquipment implements EquipmentDAO {
        final EquipmentDTO item = new EquipmentDTO();
        FakeEquipment() {
            item.setStatus(EquipmentStatus.IN_USE);
            item.setCategory(EquipmentCategory.OVEN);
            item.setAssetTag("OVEN-1");
            item.setCreditRatePerHour(new BigDecimal("3.50"));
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
        UsageSessionDTO session = new UsageSessionDTO();
        UsageSessionDTO saved;
        FakeSessions() {
            session.setSessionId(42);
            session.setUserId(7);
            session.setEquipmentId(4);
            session.setCheckInAt(LocalDateTime.now().minusSeconds(30));
        }
        public List<UsageSessionDTO> findActiveSessionByUserId(int id) {
            return id == 7 && session.getCheckOutAt() == null ? List.of(session) : List.of();
        }
        public void updateSession(UsageSessionDTO session) { saved = session; }
        public double getUsageHoursSince(int id, LocalDateTime since) {
            assertNotNull(saved.getCheckOutAt());
            return 2.5;
        }
        public int insertSession(UsageSessionDTO session) { throw new UnsupportedOperationException(); }
        public List<UsageSessionDTO> findAllActiveSessions() { throw new UnsupportedOperationException(); }
        public UsageSessionDTO findActiveSessionByEquipment(int id) { throw new UnsupportedOperationException(); }
    }

    private static class FakeLedger extends LedgerBusinessLogic {
        int userId;
        TransactionSource source;
        BigDecimal minutes;
        BigDecimal rate;
        String description;
        FakeLedger() {
            super(new TransactionDao() {
                public Transaction add(Transaction transaction) { throw new UnsupportedOperationException("Unexpected DAO call"); }
                public Transaction findById(int transactionId) { throw new UnsupportedOperationException("Unexpected DAO call"); }
                public List<Transaction> findByUser(int userId) { throw new UnsupportedOperationException("Unexpected DAO call"); }
                public List<Transaction> findByUserAndMonth(int userId, YearMonth month) { throw new UnsupportedOperationException("Unexpected DAO call"); }
            });
        }
        @Override
        public Transaction record(int userId, TransactionSource source, BigDecimal minutes,
                BigDecimal rate, String description) {
            this.userId = userId;
            this.source = source;
            this.minutes = minutes;
            this.rate = rate;
            this.description = description;
            return null;
        }
    }
}
