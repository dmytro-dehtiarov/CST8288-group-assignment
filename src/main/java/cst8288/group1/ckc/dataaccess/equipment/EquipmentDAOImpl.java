/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8288.group1.ckc.dataaccess.equipment;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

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
        // TODO: Retrieve equipment from the database.
        return new ArrayList<>();
    }

    /**
     * Returns an equipment record by its id.
     *
     * @param equipmentId the equipment id
     * @return the matching equipment
     * @throws DaoException if the equipment record cannot be retrieved
     */
    @Override
    public EquipmentDTO getEquipmentById(int equipmentId) throws DaoException {
        // TODO: Retrieve the equipment from the database.
        return null;
    }

    /**
     * Updates the status of an equipment record.
     *
     * @param equipmentId the id of the equipment to update
     * @param status the new equipment status
     * @throws DaoException if the status cannot be updated
     */
    @Override
    public void updateStatus(int equipmentId, EquipmentStatus status) throws DaoException {
        // TODO: Update the status in the database.
        // get the id and status, confirm valid, update the status
    }

    /**
     * Marks an equipment record as serviced.
     *
     * @param id the id of the equipment to mark as serviced
     * @param serviceTime the date and time of the service
     * @throws DaoException if the equipment cannot be marked as serviced
     */
    @Override
    public void markServiced(int id, LocalDateTime serviceTime) throws DaoException {
        // TODO: Record the service in the database.
    }
}
