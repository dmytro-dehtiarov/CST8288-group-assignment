package cst8288.group1.ckc.dataaccess.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.dataaccess.DatabaseTest;
import cst8288.group1.ckc.transferobjects.enums.ConsumableUnit;
import cst8288.group1.ckc.transferobjects.inventory.Consumable;
import cst8288.group1.ckc.transferobjects.inventory.ConsumableUsage;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Database tests for {@link ConsumableUsageDaoImpl}.
 *
 * @author Sam Corbett
 */
class ConsumableUsageDaoImplTest extends DatabaseTest {

    private static final int USER_ID = 1;
    private static final int EQUIPMENT_ID = 1;
    private static final int SESSION_ID = 1;
    private static final int OTHER_SESSION_ID = 2;

    private ConsumableUsageDao dao;
    private int flourId;

    @BeforeEach
    void setUp() throws SQLException, DaoException {
        Connection conn = DataSource.INSTANCE.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO users (user_id, name, email, password_hash) "
                        + "VALUES (?, 'Alice', 'alice@usage-test.test', 'x')")) {
            ps.setInt(1, USER_ID);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO equipment (equipment_id, asset_tag, make, model, category, "
                        + "credit_rate_per_hour, status, maintenance_threshold_hours) "
                        + "VALUES (?, 'OVN-001', 'Rational', 'iCombi', 'OVEN', 12.00, 'AVAILABLE', 500)")) {
            ps.setInt(1, EQUIPMENT_ID);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = conn.prepareStatement(
                "INSERT INTO usage_sessions (session_id, equipment_id, user_id, check_in_at, check_out_at) "
                        + "VALUES (?, ?, ?, '2026-11-01 09:00:00', '2026-11-01 11:00:00'), "
                        + "(?, ?, ?, '2026-11-02 09:00:00', '2026-11-02 11:00:00')")) {
            ps.setInt(1, SESSION_ID);
            ps.setInt(2, EQUIPMENT_ID);
            ps.setInt(3, USER_ID);
            ps.setInt(4, OTHER_SESSION_ID);
            ps.setInt(5, EQUIPMENT_ID);
            ps.setInt(6, USER_ID);
            ps.executeUpdate();
        }

        ConsumableDao consumableDao = new ConsumableDaoImpl();
        flourId = consumableDao.add(new Consumable("Flour", ConsumableUnit.KG,
                new BigDecimal("1.50"), new BigDecimal("10.00"))).getConsumableId();
        dao = new ConsumableUsageDaoImpl();
    }

    @Test
    void addSupportsSessionAndStandaloneUsages() throws DaoException {
        LocalDateTime time = LocalDateTime.of(2026, 11, 2, 10, 0);
        ConsumableUsage withSession = dao.add(
                new ConsumableUsage(flourId, USER_ID, SESSION_ID, new BigDecimal("2.50"), time));
        ConsumableUsage standalone = dao.add(
                new ConsumableUsage(flourId, USER_ID, null, new BigDecimal("1.25"), time));

        assertNotNull(withSession.getUsageId());
        assertTrue(withSession.getUsageId() > 0);
        assertEquals(SESSION_ID, withSession.getSessionId());
        assertNull(standalone.getSessionId());
    }

    @Test
    void findBySessionReturnsOnlyUsagesForThatSession() throws DaoException {
        LocalDateTime time = LocalDateTime.of(2026, 11, 2, 10, 0);
        ConsumableUsage match = dao.add(
                new ConsumableUsage(flourId, USER_ID, SESSION_ID, new BigDecimal("3.00"), time));
        dao.add(new ConsumableUsage(flourId, USER_ID, OTHER_SESSION_ID, new BigDecimal("4.00"), time));
        dao.add(new ConsumableUsage(flourId, USER_ID, null, new BigDecimal("1.00"), time));

        List<ConsumableUsage> found = dao.findBySession(SESSION_ID);

        assertEquals(1, found.size());
        assertEquals(match.getUsageId(), found.get(0).getUsageId());
        assertEquals(new BigDecimal("3.00"), found.get(0).getQuantity());
    }

    @Test
    void getTotalUsedAndGetUsageSinceCalculateCorrectSums() throws DaoException {
        assertEquals(0, BigDecimal.ZERO.compareTo(dao.getTotalUsed(flourId)));

        LocalDateTime oldTime = LocalDateTime.of(2026, 10, 1, 10, 0);
        LocalDateTime boundary = LocalDateTime.of(2026, 11, 1, 0, 0);
        LocalDateTime recentTime = LocalDateTime.of(2026, 11, 10, 12, 0);

        dao.add(new ConsumableUsage(flourId, USER_ID, SESSION_ID, new BigDecimal("5.00"), oldTime));
        dao.add(new ConsumableUsage(flourId, USER_ID, SESSION_ID, new BigDecimal("2.50"), boundary));
        dao.add(new ConsumableUsage(flourId, USER_ID, null, new BigDecimal("1.50"), recentTime));

        assertEquals(new BigDecimal("9.00"), dao.getTotalUsed(flourId));
        assertEquals(new BigDecimal("4.00"), dao.getUsageSince(flourId, boundary));
    }
}
