package cst8288.group1.ckc.dataaccess.inventory;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.transferobjects.inventory.ConsumableUsage;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Data access contract for {@link ConsumableUsage} records in the {@code consumable_usages} table.
 *
 * @author Sam Corbett
 */
public interface ConsumableUsageDao {

    /**
     * Inserts a new consumable usage record and returns it with its generated ID.
     *
     * @param usage the usage record to insert
     * @return the saved usage record with {@code usageId} populated
     * @throws DaoException if inserting into the database fails
     */
    ConsumableUsage add(ConsumableUsage usage) throws DaoException;

    /**
     * Finds all consumable usages recorded during a specific equipment usage session.
     *
     * @param sessionId the equipment usage session ID
     * @return matching usage records, or an empty list if none exist
     * @throws DaoException if reading from the database fails
     */
    List<ConsumableUsage> findBySession(int sessionId) throws DaoException;

    /**
     * Computes the total quantity used for a given consumable across all time.
     *
     * @param consumableId the consumable ID
     * @return total used quantity, or {@link BigDecimal#ZERO} if none
     * @throws DaoException if querying the database fails
     */
    BigDecimal getTotalUsed(int consumableId) throws DaoException;

    /**
     * Computes the quantity used for a given consumable at or after {@code since}.
     *
     * @param consumableId the consumable ID
     * @param since        inclusive lower-bound timestamp
     * @return quantity used since {@code since}, or {@link BigDecimal#ZERO} if none
     * @throws DaoException if querying the database fails
     */
    BigDecimal getUsageSince(int consumableId, LocalDateTime since) throws DaoException;
}
