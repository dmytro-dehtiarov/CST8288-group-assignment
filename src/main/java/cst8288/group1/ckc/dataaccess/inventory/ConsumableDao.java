package cst8288.group1.ckc.dataaccess.inventory;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.transferobjects.inventory.Consumable;
import java.util.List;

/**
 * Data access contract for {@link Consumable} records in the {@code consumables} table.
 *
 * @author Sam Corbett
 */
public interface ConsumableDao {

    /**
     * Returns all consumables ordered by name.
     *
     * @return all consumables, or an empty list if none exist
     * @throws DaoException if reading from the database fails
     */
    List<Consumable> findAll() throws DaoException;

    /**
     * Finds a consumable by its primary key.
     *
     * @param consumableId the consumable ID
     * @return the matching consumable, or {@code null} if not found
     * @throws DaoException if reading from the database fails
     */
    Consumable findById(int consumableId) throws DaoException;

    /**
     * Inserts a new consumable and returns it with its generated ID.
     *
     * @param consumable the consumable to insert
     * @return the saved consumable with {@code consumableId} populated
     * @throws DaoException if inserting into the database fails
     */
    Consumable add(Consumable consumable) throws DaoException;
}
