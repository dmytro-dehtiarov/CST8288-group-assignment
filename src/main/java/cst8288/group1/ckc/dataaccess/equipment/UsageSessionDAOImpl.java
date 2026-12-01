/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8288.group1.ckc.dataaccess.equipment;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.transferobjects.equipment.UsageSessionDTO;
import java.util.ArrayList;
import java.util.List;

/**
 * Data access implementation for equipment usage sessions.
 *
 * @author Andrew Caelan Roberge-Toll
 */
public class UsageSessionDAOImpl implements UsageSessionDAO {

    /**
     * Inserts a usage session record.
     *
     * @param session the usage session to insert
     * @return the id of the inserted session
     * @throws DaoException if the session cannot be inserted
     */
    @Override
    public int insertSession(UsageSessionDTO session) throws DaoException {
        // TODO: Insert the session into the database.
        // getting the sessionid back from the db
        // use Statement.RETURN_GENERATED_KEYS
        return 0;
    }

    /**
     * Updates a usage session record.
     *
     * @param session the usage session to update
     * @throws DaoException if the session cannot be updated
     */
    @Override
    public void updateSession(UsageSessionDTO session) throws DaoException {
        // TODO: Update the session in the database.
    }

    /**
     * Finds usage sessions that are still active.
     *
     * @return the list of active usage sessions
     * @throws DaoException if the sessions cannot be retrieved
     */
    @Override
    public List<UsageSessionDTO> findAllActiveSessions() throws DaoException {
        // TODO: Retrieve active sessions from the database.
        return new ArrayList<>();
    }

    /**
     * Finds an active usage session for a user.
     *
     * @param userId the user id
     * @return the active usage session for the user, or {@code null} if none is found
     * @throws DaoException if the session cannot be retrieved
     */
    @Override
    public UsageSessionDTO findActiveSessionByUserId(int userId) throws DaoException {
        // TODO: Retrieve the user's active session from the database.
        return null;
    }

    /**
     * Finds an active usage session for a piece of equipment.
     *
     * @param equipmentId the equipment id
     * @return the active usage session for the equipment, or {@code null} if none is found
     * @throws DaoException if the session cannot be retrieved
     */
    @Override
    public UsageSessionDTO findActiveSessionByEquipment(int equipmentId) throws DaoException {
        // TODO: Retrieve the equipment's active session from the database.
        return null;
    }
}
