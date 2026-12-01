/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8288.group1.ckc.dataaccess.equipment;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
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
        // TODO: Implement database insertion.
        // returning equipment id, use Statement.GET_GENERATED_KEYS
        return 0;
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
