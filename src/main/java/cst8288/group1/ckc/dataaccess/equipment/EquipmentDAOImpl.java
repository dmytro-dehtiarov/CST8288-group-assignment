/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8288.group1.ckc.dataaccess.equipment;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.transferobjects.enums.ConsumableUnit;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentStatusLineDTO;
import cst8288.group1.ckc.transferobjects.inventory.Consumable;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Data access implementation for equipment records.
 *
 * @author Andrew Caelan Roberge-Toll
 */
public class EquipmentDAOImpl implements EquipmentDAO {

    /**
     * Creates an equipment record.
     *
     * @param equipment the equipment to create
     * @return the id of the created equipment
     * @throws DaoException if the record cannot be created
     */
    @Override
    public int createEquipment(EquipmentDTO equipment) throws DaoException {
        String sql = "INSERT INTO equipment (asset_tag, make, model, category, "
                + "credit_rate_per_hour, maintenance_threshold_hours) VALUES (?, ?, ?, ?, ?, ?)";
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setString(1, equipment.getAssetTag());
                statement.setString(2, equipment.getMake());
                statement.setString(3, equipment.getModel());
                statement.setString(4, equipment.getCategory().name());
                statement.setBigDecimal(5, equipment.getCreditRatePerHour());
                statement.setInt(6, equipment.getMaintenanceThresholdHours());
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("createEquipment failed", e);
        }
        throw new DaoException("createEquipment failed: no equipment id was generated");
    }
    /**
     * Returns the equipment records.
     *
     * @return the list of equipment
     * @throws DaoException if the equipment records cannot be retrieved
     */
    @Override
    public List<EquipmentDTO> getAllEquipment() throws DaoException {
        String sql = "SELECT * FROM equipment ORDER BY equipment_id";
        List<EquipmentDTO> equipment = new ArrayList<>();
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    equipment.add(mapRow(rows));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("getAllEquipment failed", e);
        }
        return equipment;
    }

    /**
     * Returns an equipment record by its id.
     *
     * @param equipmentId the equipment id
     * @return the matching equipment, or {@code null} if none is found
     * @throws DaoException if the equipment record cannot be retrieved
     */
    @Override
    public EquipmentDTO getEquipmentById(int equipmentId) throws DaoException {
        String sql = "SELECT * FROM equipment WHERE equipment_id = ?";
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, equipmentId);
                try (ResultSet rows = statement.executeQuery()) {
                    return rows.next() ? mapRow(rows) : null;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("getEquipmentById failed", e);
        }
    }

    /**
     * Finds an equipment record by asset tag.
     *
     * @param assetTag the asset tag to find
     * @return the matching equipment, or {@code null} if none is found
     * @throws DaoException if the equipment record cannot be retrieved
     */
    @Override
    public EquipmentDTO getEquipmentByAssetTag(String assetTag) throws DaoException {
        String sql = "SELECT * FROM equipment WHERE asset_tag = ?";
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, assetTag);
                try (ResultSet rows = statement.executeQuery()) {
                    return rows.next() ? mapRow(rows) : null;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("getEquipmentByAssetTag failed", e);
        }
    }

    /**
     * Updates the status of an equipment record.
     *
     * @param equipmentId the id of the equipment to update
     * @param status the new equipment status
     * @throws DaoException if the status cannot be updated or the equipment does not exist
     */
    @Override
    public void updateStatus(int equipmentId, EquipmentStatus status) throws DaoException {
        String sql = "UPDATE equipment SET status = ? WHERE equipment_id = ?";
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setString(1, status.name());
                statement.setInt(2, equipmentId);
                if (statement.executeUpdate() == 0) {
                    throw new DaoException("updateStatus failed: no equipment with id " + equipmentId);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("updateStatus failed", e);
        }
    }

    /**
     * Records the time an equipment record was serviced.
     *
     * @param id the id of the equipment to mark as serviced
     * @param serviceTime the date and time of the service
     * @throws DaoException if the service time cannot be recorded or the equipment does not exist
     */
    @Override
    public void markServiced(int id, LocalDateTime serviceTime) throws DaoException {
        String sql = "UPDATE equipment SET last_maintenance_at = ? WHERE equipment_id = ?";
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setObject(1, serviceTime);
                statement.setInt(2, id);
                if (statement.executeUpdate() == 0) {
                    throw new DaoException("markServiced failed: no equipment with id " + id);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("markServiced failed", e);
        }
    }
    /** Retrieves all equipment and the details of any open session. */
    @Override
    public List<EquipmentStatusLineDTO> getStatusReport() throws DaoException {
        String sql = "SELECT e.*, u.name AS current_user_name, "
                + "TIMESTAMPDIFF(MINUTE, s.check_in_at, CURRENT_TIMESTAMP) AS elapsed_minutes, "
                + "c.consumable_id, c.name AS consumable_name, c.unit, "
                + "c.credit_value_per_unit, c.reorder_level "
                + "FROM equipment e "
                + "LEFT JOIN usage_sessions s ON s.equipment_id = e.equipment_id AND s.check_out_at IS NULL "
                + "LEFT JOIN users u ON u.user_id = s.user_id "
                + "LEFT JOIN (SELECT DISTINCT session_id, consumable_id FROM consumable_usages) cu "
                + "ON cu.session_id = s.session_id "
                + "LEFT JOIN consumables c ON c.consumable_id = cu.consumable_id "
                + "ORDER BY e.equipment_id, c.consumable_id";
        Map<Integer, EquipmentStatusLineDTO> lines = new LinkedHashMap<>();
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    int equipmentId = rows.getInt("equipment_id");
                    EquipmentStatusLineDTO line = lines.get(equipmentId);
                    if (line == null) {
                        line = new EquipmentStatusLineDTO();
                        line.setEquipment(mapRow(rows));
                        line.setCurrentUserName(rows.getString("current_user_name"));
                        line.setElapsedMinutes(rows.getLong("elapsed_minutes"));
                        line.setConsumablesUsed(new ArrayList<>());
                        lines.put(equipmentId, line);
                    }
                    int consumableId = rows.getInt("consumable_id");
                    if (!rows.wasNull()) {
                        line.getConsumablesUsed().add(new Consumable(consumableId,
                                rows.getString("consumable_name"),
                                ConsumableUnit.valueOf(rows.getString("unit")),
                                rows.getBigDecimal("credit_value_per_unit"),
                                rows.getBigDecimal("reorder_level")));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("getStatusReport failed", e);
        }
        return new ArrayList<>(lines.values());
    }

    /** Maps a database row to an equipment transfer object. */
    private EquipmentDTO mapRow(ResultSet row) throws SQLException {
        EquipmentDTO equipment = new EquipmentDTO();
        equipment.setEquipmentId(row.getInt("equipment_id"));
        equipment.setAssetTag(row.getString("asset_tag"));
        equipment.setMake(row.getString("make"));
        equipment.setModel(row.getString("model"));
        equipment.setCategory(EquipmentCategory.valueOf(row.getString("category")));
        equipment.setCreditRatePerHour(row.getBigDecimal("credit_rate_per_hour"));
        equipment.setStatus(EquipmentStatus.valueOf(row.getString("status")));
        equipment.setMaintenanceThresholdHours(row.getInt("maintenance_threshold_hours"));
        equipment.setLastMaintenanceAt(row.getObject("last_maintenance_at", LocalDateTime.class));
        equipment.setCreatedAt(row.getObject("created_at", LocalDateTime.class));
        return equipment;
    }

}
