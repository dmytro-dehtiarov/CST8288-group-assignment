package cst8288.group1.ckc.dataaccess.inventory;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.transferobjects.inventory.Donation;
import java.math.BigDecimal;
import java.util.List;

/**
 * Data access contract for {@link Donation} records in the {@code donations} table.
 *
 * @author Sam Corbett
 */
public interface DonationDao {

    /**
     * Inserts a new donation and returns it with its generated ID.
     *
     * @param donation the donation to insert
     * @return the saved donation with {@code donationId} populated
     * @throws DaoException if inserting into the database fails
     */
    Donation add(Donation donation) throws DaoException;

    /**
     * Finds all donations for a given consumable, ordered by donation timestamp and ID.
     *
     * @param consumableId the consumable ID
     * @return matching donations, or an empty list if none exist
     * @throws DaoException if reading from the database fails
     */
    List<Donation> findByConsumable(int consumableId) throws DaoException;

    /**
     * Computes the total quantity donated for a given consumable.
     *
     * @param consumableId the consumable ID
     * @return total donated quantity, or {@link BigDecimal#ZERO} if none
     * @throws DaoException if querying the database fails
     */
    BigDecimal getTotalDonated(int consumableId) throws DaoException;
}
