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

    private EquipmentDTO equipment() throws ValidationException {
        return new EquipmentDTO.Builder().assetTag("OVN-123").make("Rational").model("iCombi")
                .category(EquipmentCategory.OVEN).creditRatePerHour(new BigDecimal("12.50"))
                .maintenanceThresholdHours(500).build();
    }
}
