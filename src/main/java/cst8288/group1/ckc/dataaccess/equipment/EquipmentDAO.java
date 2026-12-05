/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package cst8288.group1.ckc.dataaccess.equipment;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentStatusLineDTO;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Defines data access operations for equipment.
 *
 * @author Andrew Caelan Roberge-Toll
 */
public interface EquipmentDAO {
    
    /**
     * Creates an equipment record.
     *
     * @param equipment the equipment to create
     * @return the id of the created equipment
     * @throws DaoException if the record cannot be created
     */
    public int createEquipment(EquipmentDTO equipment) throws DaoException;
    
    // getall
    /**
     * Returns the equipment records.
     *
     * @return the list of equipment
     * @throws DaoException if the equipment records cannot be retrieved
     */
    public List<EquipmentDTO> getAllEquipment() throws DaoException;
    
    // getsinglebyid
    /**
     * Returns an equipment record by its id.
     *
     * @param equipmentId the equipment id
     * @return the matching equipment, or {@code null} if none is found
     * @throws DaoException if the equipment record cannot be retrieved
     */
    public EquipmentDTO getEquipmentById(int equipmentId) throws DaoException;
    
    /**
     * Finds an equipment record by asset tag.
     *
     * @param assetTag the asset tag to find
     * @return the matching equipment, or {@code null} if none is found
     * @throws DaoException if the equipment record cannot be retrieved
     */
    public EquipmentDTO getEquipmentByAssetTag(String assetTag) throws DaoException;

    // update status
    /**
     * Updates the status of an equipment record.
     *
     * @param equipmentId the id of the equipment to update
     * @param status the new equipment status
     * @throws DaoException if the status cannot be updated or the equipment does not exist
     */
    public void updateStatus(int equipmentId, EquipmentStatus status) throws DaoException;
    
    /**
     * Records the time an equipment record was serviced.
     *
     * @param id the id of the equipment to mark as serviced
     * @param serviceTime the date and time of the service
     * @throws DaoException if the service time cannot be recorded or the equipment does not exist
     */
    public void markServiced(int id, LocalDateTime serviceTime) throws DaoException;
    
    
    /**
     * Retrieves and builds equipment status lines for the equipment status report.
     * Each line contains equipment details, the current user, elapsed time,
     * and consumables used.
     *
     * @return the list of equipment status lines for the report
     * @throws DaoException if the report data cannot be retrieved
     */
    public List<EquipmentStatusLineDTO> getStatusReport() throws DaoException;
    
    
}
