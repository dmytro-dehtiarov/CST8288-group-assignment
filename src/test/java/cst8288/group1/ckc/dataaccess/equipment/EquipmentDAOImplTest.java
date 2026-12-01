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
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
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
    void duplicateAssetTagThrowsDaoException() throws DaoException, ValidationException {
        EquipmentDAOImpl dao = new EquipmentDAOImpl();
        dao.createEquipment(equipment());
        DaoException error = assertThrows(DaoException.class, () -> dao.createEquipment(equipment()));
        assertTrue(error.getCause() instanceof SQLException);
    }

    private EquipmentDTO equipment() throws ValidationException {
        return new EquipmentDTO.Builder().assetTag("OVN-123").make("Rational").model("iCombi")
                .category(EquipmentCategory.OVEN).creditRatePerHour(12.5)
                .maintenanceThresholdHours(500).build();
    }
}
