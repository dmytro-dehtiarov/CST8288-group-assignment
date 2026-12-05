package cst8288.group1.ckc.dataaccess.equipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.dataaccess.DatabaseTest;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Database tests for creating equipment. */
class EquipmentDAOImplTest extends DatabaseTest {

    @Test
    void createEquipmentSavesRegistrationDetailsAndReturnsId()
            throws DaoException, ValidationException, SQLException {
        EquipmentDTO equipment = equipment();
        int id = new EquipmentDAOImpl().createEquipment(equipment);

        assertTrue(id > 0);
        assertEquals(0, equipment.getEquipmentId());
        Connection connection = DataSource.INSTANCE.getConnection();
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT * FROM equipment WHERE equipment_id = ?")) {
            statement.setInt(1, id);
            try (ResultSet row = statement.executeQuery()) {
                assertTrue(row.next());
                assertEquals("OVN-123", row.getString("asset_tag"));
                assertEquals("Rational", row.getString("make"));
                assertEquals("iCombi", row.getString("model"));
                assertEquals("OVEN", row.getString("category"));
                assertEquals(new BigDecimal("12.50"), row.getBigDecimal("credit_rate_per_hour"));
                assertEquals(500, row.getInt("maintenance_threshold_hours"));
                assertEquals("AVAILABLE", row.getString("status"));
                assertNull(row.getTimestamp("last_maintenance_at"));
                assertNotNull(row.getTimestamp("created_at"));
            }
        }
    }

    @Test
    void findsEquipmentAndMapsEveryField() throws DaoException, ValidationException {
        EquipmentDAOImpl dao = new EquipmentDAOImpl();
        assertTrue(dao.getAllEquipment().isEmpty());
        assertNull(dao.getEquipmentById(999));
        int id = dao.createEquipment(equipment());
        EquipmentDTO found = dao.getEquipmentById(id);
        assertEquals(id, found.getEquipmentId());
        assertEquals("OVN-123", found.getAssetTag());
        assertEquals("Rational", found.getMake());
        assertEquals("iCombi", found.getModel());
        assertEquals(EquipmentCategory.OVEN, found.getCategory());
        assertEquals(new BigDecimal("12.50"), found.getCreditRatePerHour());
        assertEquals(EquipmentStatus.AVAILABLE, found.getStatus());
        assertEquals(500, found.getMaintenanceThresholdHours());
        assertNull(found.getLastMaintenanceAt());
        assertNotNull(found.getCreatedAt());
        List<EquipmentDTO> all = dao.getAllEquipment();
        assertEquals(1, all.size());
        assertEquals(id, all.get(0).getEquipmentId());
    }

    @Test
    void findsEquipmentByAssetTag() throws DaoException, ValidationException {
        EquipmentDAOImpl dao = new EquipmentDAOImpl();
        assertNull(dao.getEquipmentByAssetTag("OVN-123"));
        int id = dao.createEquipment(equipment());
        EquipmentDTO found = dao.getEquipmentByAssetTag("OVN-123");
        assertEquals(id, found.getEquipmentId());
        assertEquals("OVN-123", found.getAssetTag());
        assertNull(dao.getEquipmentByAssetTag("OTHER"));
    }

    @Test
    void updatesStatusAndServiceTime() throws DaoException, ValidationException {
        EquipmentDAOImpl dao = new EquipmentDAOImpl();
        int id = dao.createEquipment(equipment());
        LocalDateTime serviceTime = LocalDateTime.of(2026, 11, 30, 10, 15);
        dao.updateStatus(id, EquipmentStatus.DOWN_FOR_MAINTENANCE);
        dao.markServiced(id, serviceTime);
        EquipmentDTO found = dao.getEquipmentById(id);
        assertEquals(EquipmentStatus.DOWN_FOR_MAINTENANCE, found.getStatus());
        assertEquals(serviceTime, found.getLastMaintenanceAt());
        dao.updateStatus(id, EquipmentStatus.DOWN_FOR_MAINTENANCE);
        dao.markServiced(id, serviceTime);
    }

    @Test
    void updatesRejectUnknownEquipment() {
        EquipmentDAOImpl dao = new EquipmentDAOImpl();
        assertThrows(DaoException.class, () -> dao.updateStatus(999, EquipmentStatus.IN_USE));
        assertThrows(DaoException.class, () -> dao.markServiced(999, LocalDateTime.now()));
    }

    @Test
    void statusReportIncludesAllEquipmentAndOnlyOpenSessionConsumables() throws Exception {
        EquipmentDAOImpl dao = new EquipmentDAOImpl();
        int activeId = dao.createEquipment(equipment());
        EquipmentDTO idle = equipment();
        idle.setAssetTag("OVN-456");
        int idleId = dao.createEquipment(idle);
        dao.updateStatus(activeId, EquipmentStatus.IN_USE);
        Connection connection = DataSource.INSTANCE.getConnection();
        try (java.sql.Statement statement = connection.createStatement()) {
            statement.executeUpdate("INSERT INTO users (user_id, name, email, password_hash) VALUES (1, 'Alice', 'alice@example.com', 'x')");
            statement.executeUpdate("INSERT INTO consumables (consumable_id, name, unit, credit_value_per_unit, reorder_level) VALUES (1, 'Flour', 'KG', 1.50, 10), (2, 'Sugar', 'KG', 2.00, 5), (3, 'Old', 'UNIT', 1, 0)");
            statement.executeUpdate("INSERT INTO usage_sessions (session_id, equipment_id, user_id, check_in_at, check_out_at) VALUES (1, " + activeId + ", 1, CURRENT_TIMESTAMP - INTERVAL 30 MINUTE, NULL), (2, " + activeId + ", 1, CURRENT_TIMESTAMP - INTERVAL 2 HOUR, CURRENT_TIMESTAMP - INTERVAL 1 HOUR)");
            statement.executeUpdate("INSERT INTO consumable_usages (consumable_id, user_id, session_id, quantity) VALUES (1, 1, 1, 1), (1, 1, 1, 2), (2, 1, 1, 1), (3, 1, 2, 1), (3, 1, NULL, 1)");
        }
        var report = dao.getStatusReport();
        assertEquals(2, report.size());
        var active = report.get(0);
        assertEquals(activeId, active.getEquipment().getEquipmentId());
        assertEquals("Rational", active.getEquipment().getMake());
        assertEquals("iCombi", active.getEquipment().getModel());
        assertEquals(EquipmentStatus.IN_USE, active.getEquipment().getStatus());
        assertEquals("Alice", active.getCurrentUserName());
        assertTrue(active.getElapsedMinutes() >= 30 && active.getElapsedMinutes() <= 31);
        assertEquals(2, active.getConsumablesUsed().size());
        assertEquals("Flour", active.getConsumablesUsed().get(0).getName());
        assertEquals(new BigDecimal("1.50"), active.getConsumablesUsed().get(0).getCreditValuePerUnit());
        assertEquals("Sugar", active.getConsumablesUsed().get(1).getName());
        var noSession = report.get(1);
        assertEquals(idleId, noSession.getEquipment().getEquipmentId());
        assertNull(noSession.getCurrentUserName());
        assertEquals(0, noSession.getElapsedMinutes());
        assertTrue(noSession.getConsumablesUsed().isEmpty());
    }

    @Test
    void statusReportIncludesOpenSessionWithoutConsumables() throws Exception {
        EquipmentDAOImpl dao = new EquipmentDAOImpl();
        assertTrue(dao.getStatusReport().isEmpty());
        int id = dao.createEquipment(equipment());
        try (java.sql.Statement statement = DataSource.INSTANCE.getConnection().createStatement()) {
            statement.executeUpdate("INSERT INTO users (user_id, name, email, password_hash) VALUES (1, 'Alice', 'alice@example.com', 'x')");
            statement.executeUpdate("INSERT INTO usage_sessions (equipment_id, user_id, check_in_at) VALUES (" + id + ", 1, CURRENT_TIMESTAMP)");
        }
        var report = dao.getStatusReport();
        assertEquals(1, report.size());
        assertEquals("Alice", report.get(0).getCurrentUserName());
        assertTrue(report.get(0).getConsumablesUsed().isEmpty());
    }

    private EquipmentDTO equipment() throws ValidationException {
        return new EquipmentDTO.Builder().assetTag("OVN-123").make("Rational").model("iCombi")
                .category(EquipmentCategory.OVEN).creditRatePerHour(new BigDecimal("12.50"))
                .maintenanceThresholdHours(500).build();
    }
}
