package cst8288.group1.ckc.business.inventory;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.ledger.LedgerBusinessLogic;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.inventory.ConsumableDao;
import cst8288.group1.ckc.dataaccess.inventory.ConsumableUsageDao;
import cst8288.group1.ckc.dataaccess.inventory.DonationDao;
import cst8288.group1.ckc.transferobjects.enums.TransactionSource;
import cst8288.group1.ckc.transferobjects.inventory.Consumable;
import cst8288.group1.ckc.transferobjects.inventory.ConsumableUsage;
import cst8288.group1.ckc.transferobjects.inventory.Donation;
import cst8288.group1.ckc.transferobjects.inventory.InventoryReportLine;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Coordinates consumable donations, usage tracking, and inventory reporting.
 * Stock is always computed from donations minus usages rather than stored.
 * Credits and debits are delegated exclusively to {@link LedgerBusinessLogic}.
 *
 * @author Sam Corbett
 */
public class InventoryBusinessLogic {

    private static final BigDecimal REPORT_WINDOW_DAYS = BigDecimal.valueOf(30);

    private final ConsumableDao consumableDao;
    private final DonationDao donationDao;
    private final ConsumableUsageDao usageDao;
    private final LedgerBusinessLogic ledger;

    /**
     * Creates the inventory business logic service.
     *
     * @param consumableDao DAO for consumables
     * @param donationDao   DAO for donations
     * @param usageDao      DAO for consumable usages
     * @param ledger        ledger service for recording donation credits and usage debits
     */
    public InventoryBusinessLogic(ConsumableDao consumableDao,
                                  DonationDao donationDao,
                                  ConsumableUsageDao usageDao,
                                  LedgerBusinessLogic ledger) {
        this.consumableDao = Objects.requireNonNull(consumableDao, "consumableDao");
        this.donationDao = Objects.requireNonNull(donationDao, "donationDao");
        this.usageDao = Objects.requireNonNull(usageDao, "usageDao");
        this.ledger = Objects.requireNonNull(ledger, "ledger");
    }

    /**
     * Returns all registered consumables.
     *
     * @return all consumables, or an empty list if none exist
     * @throws DaoException if reading from the database fails
     */
    public List<Consumable> getAllConsumables() throws DaoException {
        return consumableDao.findAll();
    }

    /**
     * Computes current stock on hand (total donated minus total used) for a consumable.
     *
     * @param consumableId the consumable ID
     * @return the current stock level
     * @throws DaoException if querying donations or usages fails
     */
    public BigDecimal getCurrentStock(int consumableId) throws DaoException {
        BigDecimal donated = donationDao.getTotalDonated(consumableId);
        BigDecimal used = usageDao.getTotalUsed(consumableId);
        return donated.subtract(used);
    }

    /**
     * Records a member's consumable donation and credits their ledger account.
     *
     * @param userId       the donating member's user ID
     * @param consumableId the donated consumable ID
     * @param quantity     the donated quantity (must be strictly greater than zero)
     * @return the saved donation
     * @throws ValidationException if quantity is not positive, the consumable does not exist,
     *                             or the ledger rejects the transaction (e.g. amount rounds to 0)
     * @throws DaoException        if persisting the ledger transaction or donation fails
     */
    public Donation donate(int userId, int consumableId, BigDecimal quantity)
            throws ValidationException, DaoException {
        requirePositiveQuantity(quantity);
        Consumable consumable = requireConsumable(consumableId);

        String description = "Donation: "
                + quantity + " " + consumable.getUnit().name().toLowerCase() + " " + consumable.getName();
        ledger.record(userId, TransactionSource.DONATION, quantity,
                consumable.getCreditValuePerUnit(), description);
        return donationDao.add(
                new Donation(consumableId, userId, quantity, LocalDateTime.now()));
    }

    /**
     * Records a member's consumable usage (optionally linked to an active equipment session)
     * and debits their ledger account.
     *
     * @param userId       the consuming member's user ID
     * @param consumableId the consumed item's ID
     * @param quantity     the consumed quantity (must be positive and not exceed current stock)
     * @param sessionId    the active equipment session ID, or {@code null} if standalone
     * @return the saved usage record
     * @throws ValidationException if quantity is not positive, consumable does not exist,
     *                             quantity exceeds current stock, or the ledger rejects the transaction
     * @throws DaoException        if reading stock or persisting the ledger transaction or usage fails
     */
    public ConsumableUsage use(int userId, int consumableId, BigDecimal quantity, Integer sessionId)
            throws ValidationException, DaoException {
        requirePositiveQuantity(quantity);
        Consumable consumable = requireConsumable(consumableId);

        BigDecimal currentStock = getCurrentStock(consumableId);
        if (quantity.compareTo(currentStock) > 0) {
            throw new ValidationException("Insufficient stock for " + consumable.getName()
                    + ": available " + currentStock + " " + consumable.getUnit().name());
        }

        String description = "Usage: "
                + quantity + " " + consumable.getUnit().name().toLowerCase() + " " + consumable.getName();
        ledger.record(userId, TransactionSource.CONSUMABLE_USE, quantity,
                consumable.getCreditValuePerUnit(), description);
        return usageDao.add(
                new ConsumableUsage(consumableId, userId, sessionId, quantity, LocalDateTime.now()));
    }

    /**
     * Finds all consumable usages recorded during a specific equipment usage session.
     *
     * @param sessionId the equipment usage session ID
     * @return matching usage records, or an empty list if none exist
     * @throws DaoException if reading from the database fails
     */
    public List<ConsumableUsage> findUsageBySession(int sessionId) throws DaoException {
        return usageDao.findBySession(sessionId);
    }

    /**
     * Builds the inventory report for all consumables, including current stock,
     * 30-day daily consumption rate, projected days until depletion, and reorder-level flag.
     *
     * @return report lines for every consumable
     * @throws DaoException if reading consumables, donations, or usages fails
     */
    public List<InventoryReportLine> getInventoryReport() throws DaoException {
        List<Consumable> consumables = consumableDao.findAll();
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<InventoryReportLine> report = new ArrayList<>(consumables.size());

        for (Consumable consumable : consumables) {
            int id = consumable.getConsumableId();
            BigDecimal currentStock = getCurrentStock(id);
            BigDecimal usedLast30Days = usageDao.getUsageSince(id, thirtyDaysAgo);
            BigDecimal consumptionRate = usedLast30Days.divide(
                    REPORT_WINDOW_DAYS, 2, RoundingMode.HALF_UP);

            BigDecimal projectedDays = null;
            if (consumptionRate.signum() > 0) {
                projectedDays = currentStock.max(BigDecimal.ZERO)
                        .divide(consumptionRate, 1, RoundingMode.HALF_UP);
            }

            report.add(new InventoryReportLine(
                    id,
                    consumable.getName(),
                    consumable.getUnit(),
                    currentStock,
                    consumable.getReorderLevel(),
                    consumable.getCreditValuePerUnit(),
                    consumptionRate,
                    projectedDays));
        }
        return report;
    }

    private static void requirePositiveQuantity(BigDecimal quantity) throws ValidationException {
        if (quantity == null || quantity.signum() <= 0) {
            throw new ValidationException("Quantity must be greater than 0");
        }
    }

    private Consumable requireConsumable(int consumableId) throws ValidationException, DaoException {
        Consumable consumable = consumableDao.findById(consumableId);
        if (consumable == null) {
            throw new ValidationException("Consumable not found");
        }
        return consumable;
    }
}