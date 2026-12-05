/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Interface.java to edit this template
 */
package cst8288.group1.ckc.dataaccess.equipment;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.transferobjects.equipment.UsageSessionDTO;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Defines data access operations for equipment usage sessions.
 *
 * @author Andrew Caelan Roberge-Toll
 */
public interface UsageSessionDAO {

    /**
     * Totals completed usage for equipment since its last maintenance.
     * Sessions spanning maintenance contribute only their time after it. Active
     * sessions are excluded. A null maintenance time counts all completed usage.
     *
     * @param equipmentId the equipment to measure
     * @param lastMaintenanceAt start of the period, or null for all usage
     * @return total usage in hours, or zero if there are no matching sessions
     * @throws DaoException if the sessions cannot be retrieved
     */
    public double getUsageHoursSince(int equipmentId, LocalDateTime lastMaintenanceAt) throws DaoException;
    
    /**
     * Inserts a usage session record.
     *
     * @param session the usage session to insert
     * @return the id of the inserted session
     * @throws DaoException if the session cannot be inserted
     */
    public int insertSession(UsageSessionDTO session) throws DaoException;
    
    /**
     * Updates a usage session record.
     *
     * @param session the usage session to update
     * @throws DaoException if the session cannot be updated or does not exist
     */
    public void updateSession(UsageSessionDTO session) throws DaoException;
    
    /**
     * Finds usage sessions that are still active.
     *
     * @return the list of active usage sessions
     * @throws DaoException if the sessions cannot be retrieved
     */
    public List<UsageSessionDTO> findAllActiveSessions() throws DaoException;
    
    
    /**
     * Finds all active usage sessions for a user, ordered by session id.
     *
     * @param userId the user id
     * @return the active sessions, or an empty list if none are found
     * @throws DaoException if the sessions cannot be retrieved
     */
    public List<UsageSessionDTO> findActiveSessionByUserId(int userId) throws DaoException;
    
    
    /**
     * Finds an active usage session for a piece of equipment.
     *
     * @param equipmentId the equipment id
     * @return the active usage session for the equipment, or {@code null} if none is found
     * @throws DaoException if the session cannot be retrieved
     */
    public UsageSessionDTO findActiveSessionByEquipment(int equipmentId) throws DaoException;
}
