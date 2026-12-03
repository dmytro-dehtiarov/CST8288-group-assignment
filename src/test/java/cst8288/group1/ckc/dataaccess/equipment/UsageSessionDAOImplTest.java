package cst8288.group1.ckc.dataaccess.equipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.dataaccess.DatabaseTest;
import cst8288.group1.ckc.transferobjects.equipment.UsageSessionDTO;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** Database tests for usage sessions and the active equipment constraint. */
class UsageSessionDAOImplTest extends DatabaseTest {
    private static final LocalDateTime START = LocalDateTime.of(2026, 11, 30, 10, 0);
    private final UsageSessionDAO dao = new UsageSessionDAOImpl();

    @BeforeEach
    void insertUsersAndEquipment() throws SQLException {
        Connection connection = DataSource.INSTANCE.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("INSERT INTO users (user_id, name, email, password_hash) VALUES "
                    + "(1, 'One', 'one@test.example', 'x'), (2, 'Two', 'two@test.example', 'x')");
            statement.executeUpdate("INSERT INTO equipment (equipment_id, asset_tag, make, model, category, "
                    + "credit_rate_per_hour, maintenance_threshold_hours) VALUES "
                    + "(1, 'A', 'Make', 'Model', 'OVEN', 1, 100), "
                    + "(2, 'B', 'Make', 'Model', 'MIXER', 2, 200)");
        }
    }

    @Test
    void totalsCompletedUsageSinceMaintenanceIncludingOverlap() throws DaoException {
        UsageSessionDTO before = session(1, 1);
        before.setCheckInAt(START.minusHours(3));
        before.setCheckOutAt(START.minusHours(2));
        dao.insertSession(before);
        UsageSessionDTO overlap = session(1, 1);
        overlap.setCheckInAt(START.minusMinutes(30));
        overlap.setCheckOutAt(START.plusMinutes(30));
        dao.insertSession(overlap);
        UsageSessionDTO after = session(1, 1);
        after.setCheckInAt(START.plusHours(1));
        after.setCheckOutAt(START.plusHours(3));
        dao.insertSession(after);
        UsageSessionDTO other = session(2, 2);
        other.setCheckOutAt(START.plusHours(8));
        dao.insertSession(other);
        dao.insertSession(session(1, 1)); // active sessions are not counted

        assertEquals(2.5, dao.getUsageHoursSince(1, START), 0.000001);
        assertEquals(4.0, dao.getUsageHoursSince(1, null), 0.000001);
        assertEquals(0.0, dao.getUsageHoursSince(1, START.plusDays(1)), 0.000001);
        assertEquals(0.0, dao.getUsageHoursSince(999, null), 0.000001);
    }

    @Test
    void insertsAndFindsActiveSessions() throws DaoException {
        assertTrue(dao.findAllActiveSessions().isEmpty());
        assertTrue(dao.findActiveSessionByUserId(1).isEmpty());
        assertNull(dao.findActiveSessionByEquipment(1));
        UsageSessionDTO first = session(1, 1);
        int id = dao.insertSession(first);
        int secondId = dao.insertSession(session(2, 2));
        assertTrue(id > 0);
        assertEquals(0, first.getSessionId());
        UsageSessionDTO found = dao.findActiveSessionByEquipment(1);
        assertEquals(id, found.getSessionId());
        assertEquals(1, found.getEquipmentId());
        assertEquals(1, found.getUserId());
        assertEquals(START, found.getCheckInAt());
        assertNull(found.getCheckOutAt());
        assertEquals(List.of(id), dao.findActiveSessionByUserId(1).stream().map(UsageSessionDTO::getSessionId).toList());
        List<UsageSessionDTO> sessions = dao.findAllActiveSessions();
        assertEquals(List.of(id, secondId), sessions.stream().map(UsageSessionDTO::getSessionId).toList());
    }

    @Test
    void rejectsSecondActiveSessionForSameEquipmentUntilCheckout() throws DaoException {
        UsageSessionDTO first = session(1, 1);
        int id = dao.insertSession(first);
        DaoException error = assertThrows(DaoException.class, () -> dao.insertSession(session(1, 2)));
        assertTrue(error.getCause() instanceof SQLException);
        assertEquals(1, dao.findAllActiveSessions().size());
        first.setSessionId(id);
        first.setCheckOutAt(START.plusHours(1));
        dao.updateSession(first);
        assertTrue(dao.findActiveSessionByUserId(1).isEmpty());
        assertNull(dao.findActiveSessionByEquipment(1));
        int nextId = dao.insertSession(session(1, 2));
        assertEquals(nextId, dao.findActiveSessionByEquipment(1).getSessionId());
    }

    @Test
    void updateChangesFieldsAndRejectsUnknownSession() throws DaoException {
        UsageSessionDTO original = session(1, 1);
        original.setSessionId(dao.insertSession(original));
        original.setEquipmentId(2);
        original.setUserId(2);
        original.setCheckInAt(START.plusHours(1));
        dao.updateSession(original);
        UsageSessionDTO found = dao.findActiveSessionByEquipment(2);
        assertEquals(original.getSessionId(), found.getSessionId());
        assertEquals(2, found.getUserId());
        assertEquals(START.plusHours(1), found.getCheckInAt());
        assertNull(dao.findActiveSessionByEquipment(1));
        original.setSessionId(999);
        assertThrows(DaoException.class, () -> dao.updateSession(original));
    }

    @Test
    void userLookupReturnsAllActiveSessionsForUser() throws DaoException {
        int first = dao.insertSession(session(1, 1));
        int second = dao.insertSession(session(2, 1));
        List<UsageSessionDTO> sessions = dao.findActiveSessionByUserId(1);
        assertEquals(List.of(first, second), sessions.stream().map(UsageSessionDTO::getSessionId).toList());
        assertEquals(List.of(1, 2), sessions.stream().map(UsageSessionDTO::getEquipmentId).toList());
        assertTrue(sessions.stream().allMatch(session -> session.getUserId() == 1 && session.getCheckOutAt() == null));
        assertTrue(dao.findActiveSessionByUserId(2).isEmpty());
    }

    private UsageSessionDTO session(int equipmentId, int userId) {
        UsageSessionDTO session = new UsageSessionDTO();
        session.setEquipmentId(equipmentId);
        session.setUserId(userId);
        session.setCheckInAt(START);
        return session;
    }
}
