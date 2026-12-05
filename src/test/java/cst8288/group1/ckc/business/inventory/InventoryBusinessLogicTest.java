package cst8288.group1.ckc.business.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.ledger.LedgerBusinessLogic;
import cst8288.group1.ckc.dataaccess.inventory.ConsumableDao;
import cst8288.group1.ckc.dataaccess.inventory.ConsumableUsageDao;
import cst8288.group1.ckc.dataaccess.inventory.DonationDao;
import cst8288.group1.ckc.dataaccess.ledger.TransactionDao;
import cst8288.group1.ckc.transferobjects.enums.ConsumableUnit;
import cst8288.group1.ckc.transferobjects.enums.TransactionSource;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;
import cst8288.group1.ckc.transferobjects.inventory.Consumable;
import cst8288.group1.ckc.transferobjects.inventory.ConsumableUsage;
import cst8288.group1.ckc.transferobjects.inventory.Donation;
import cst8288.group1.ckc.transferobjects.inventory.InventoryReportLine;
import cst8288.group1.ckc.transferobjects.ledger.Transaction;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link InventoryBusinessLogic} using fake DAOs and a recording ledger.
 *
 * @author Sam Corbett
 */
class InventoryBusinessLogicTest {

    private static final int USER_ID = 1;
    private static final int FLOUR_ID = 1;
    private static final int SUGAR_ID = 2;

    private FakeConsumableDao consumableDao;
    private FakeDonationDao donationDao;
    private FakeUsageDao usageDao;
    private RecordingLedger ledger;
    private InventoryBusinessLogic logic;

    @BeforeEach
    void setUp() {
        consumableDao = new FakeConsumableDao();
        donationDao = new FakeDonationDao();
        usageDao = new FakeUsageDao();
        ledger = new RecordingLedger();
        logic = new InventoryBusinessLogic(consumableDao, donationDao, usageDao, ledger);

        consumableDao.add(new Consumable(FLOUR_ID, "All-purpose flour", ConsumableUnit.KG,
                new BigDecimal("1.50"), new BigDecimal("20.00")));
        consumableDao.add(new Consumable(SUGAR_ID, "White sugar", ConsumableUnit.KG,
                new BigDecimal("2.00"), new BigDecimal("10.00")));
    }

    @Test
    void constructorRejectsNullDependencies() {
        assertThrows(NullPointerException.class,
                () -> new InventoryBusinessLogic(null, donationDao, usageDao, ledger));
        assertThrows(NullPointerException.class,
                () -> new InventoryBusinessLogic(consumableDao, null, usageDao, ledger));
        assertThrows(NullPointerException.class,
                () -> new InventoryBusinessLogic(consumableDao, donationDao, null, ledger));
        assertThrows(NullPointerException.class,
                () -> new InventoryBusinessLogic(consumableDao, donationDao, usageDao, null));
    }

    @Test
    void donateSavesDonationAndRecordsCreditThroughLedger() throws Exception {
        Donation saved = logic.donate(USER_ID, FLOUR_ID, new BigDecimal("10.00"));

        assertNotNull(saved.getDonationId());
        assertEquals(1, donationDao.donations.size());
        assertEquals(new BigDecimal("10.00"), saved.getQuantity());
        assertEquals(1, ledger.calls.size());

        LedgerCall call = ledger.calls.get(0);
        assertEquals(USER_ID, call.userId);
        assertEquals(TransactionSource.DONATION, call.source);
        assertEquals(new BigDecimal("10.00"), call.units);
        assertEquals(new BigDecimal("1.50"), call.unitRate);
    }

    @Test
    void donateRejectsNonPositiveQuantityAndUnknownConsumable() {
        assertThrows(ValidationException.class,
                () -> logic.donate(USER_ID, FLOUR_ID, null));
        assertThrows(ValidationException.class,
                () -> logic.donate(USER_ID, FLOUR_ID, BigDecimal.ZERO));
        assertThrows(ValidationException.class,
                () -> logic.donate(USER_ID, FLOUR_ID, new BigDecimal("-2.00")));
        assertThrows(ValidationException.class,
                () -> logic.donate(USER_ID, 999, new BigDecimal("5.00")));
        assertTrue(donationDao.donations.isEmpty());
        assertTrue(ledger.calls.isEmpty());
    }

    @Test
    void useChecksStockSavesUsageWithSessionAndDebitsThroughLedger() throws Exception {
        donationDao.donations.add(new Donation(1, FLOUR_ID, USER_ID,
                new BigDecimal("25.00"), LocalDateTime.now().minusDays(2)));

        ConsumableUsage saved = logic.use(USER_ID, FLOUR_ID, new BigDecimal("5.00"), 42);

        assertNotNull(saved.getUsageId());
        assertEquals(42, saved.getSessionId());
        assertEquals(new BigDecimal("5.00"), saved.getQuantity());
        assertEquals(1, ledger.calls.size());

        LedgerCall call = ledger.calls.get(0);
        assertEquals(USER_ID, call.userId);
        assertEquals(TransactionSource.CONSUMABLE_USE, call.source);
        assertEquals(new BigDecimal("5.00"), call.units);
        assertEquals(new BigDecimal("1.50"), call.unitRate);
    }

    @Test
    void useAllowsNullSessionIdWhenStandalone() throws Exception {
        donationDao.donations.add(new Donation(1, FLOUR_ID, USER_ID,
                new BigDecimal("10.00"), LocalDateTime.now().minusDays(1)));

        ConsumableUsage saved = logic.use(USER_ID, FLOUR_ID, new BigDecimal("2.00"), null);

        assertNull(saved.getSessionId());
        assertEquals(1, usageDao.usages.size());
    }

    @Test
    void useRejectsQuantityExceedingCurrentStock() {
        donationDao.donations.add(new Donation(1, FLOUR_ID, USER_ID,
                new BigDecimal("5.00"), LocalDateTime.now().minusDays(2)));
        usageDao.usages.add(new ConsumableUsage(1, FLOUR_ID, USER_ID, 1,
                new BigDecimal("2.00"), LocalDateTime.now().minusDays(1)));

        ValidationException ex = assertThrows(ValidationException.class,
                () -> logic.use(USER_ID, FLOUR_ID, new BigDecimal("3.01"), 1));
        assertTrue(ex.getMessage().contains("Insufficient stock"));
        assertEquals(1, usageDao.usages.size());
        assertTrue(ledger.calls.isEmpty());
    }

    @Test
    void useRejectsNonPositiveQuantityAndUnknownConsumable() {
        assertThrows(ValidationException.class,
                () -> logic.use(USER_ID, FLOUR_ID, BigDecimal.ZERO, null));
        assertThrows(ValidationException.class,
                () -> logic.use(USER_ID, FLOUR_ID, new BigDecimal("-1.00"), null));
        assertThrows(ValidationException.class,
                () -> logic.use(USER_ID, 999, new BigDecimal("1.00"), null));
    }

    @Test
    void findUsageBySessionDelegatesToDao() throws Exception {
        usageDao.usages.add(new ConsumableUsage(1, FLOUR_ID, USER_ID, 7,
                new BigDecimal("4.00"), LocalDateTime.now()));
        usageDao.usages.add(new ConsumableUsage(2, SUGAR_ID, USER_ID, 8,
                new BigDecimal("1.00"), LocalDateTime.now()));

        List<ConsumableUsage> found = logic.findUsageBySession(7);
        assertEquals(1, found.size());
        assertEquals(FLOUR_ID, found.get(0).getConsumableId());
    }

    @Test
    void getInventoryReportComputesStockRateProjectedDaysAndReorderFlag() throws Exception {
        // Flour: donated 45, used 30 in last 30 days -> stock = 15 (below reorder 20),
        // rate = 30 / 30 = 1.00/day, projected = 15 / 1.00 = 15.0 days.
        donationDao.donations.add(new Donation(1, FLOUR_ID, USER_ID,
                new BigDecimal("45.00"), LocalDateTime.now().minusDays(10)));
        usageDao.usages.add(new ConsumableUsage(1, FLOUR_ID, USER_ID, null,
                new BigDecimal("30.00"), LocalDateTime.now().minusDays(5)));

        // Sugar: donated 15, used 0 in last 30 days -> stock = 15 (not below reorder 10),
        // rate = 0.00/day, projected = null (none when rate is 0).
        donationDao.donations.add(new Donation(2, SUGAR_ID, USER_ID,
                new BigDecimal("15.00"), LocalDateTime.now().minusDays(10)));

        List<InventoryReportLine> report = logic.getInventoryReport();
        assertEquals(2, report.size());

        InventoryReportLine flour = report.get(0);
        assertEquals("All-purpose flour", flour.getName());
        assertEquals(ConsumableUnit.KG, flour.getUnit());
        assertEquals(new BigDecimal("15.00"), flour.getCurrentStock());
        assertEquals(new BigDecimal("1.00"), flour.getConsumptionRate());
        assertEquals(new BigDecimal("15.0"), flour.getProjectedDaysUntilDepletion());
        assertTrue(flour.isBelowReorderLevel());

        InventoryReportLine sugar = report.get(1);
        assertEquals("White sugar", sugar.getName());
        assertEquals(new BigDecimal("15.00"), sugar.getCurrentStock());
        assertEquals(0, BigDecimal.ZERO.compareTo(sugar.getConsumptionRate()));
        assertNull(sugar.getProjectedDaysUntilDepletion());
        assertFalse(sugar.isBelowReorderLevel());
    }

    private static class FakeConsumableDao implements ConsumableDao {
        private final Map<Integer, Consumable> store = new LinkedHashMap<>();
        private int nextId = 1;

        @Override
        public List<Consumable> findAll() {
            return new ArrayList<>(store.values());
        }

        @Override
        public Consumable findById(int consumableId) {
            return store.get(consumableId);
        }

        @Override
        public Consumable add(Consumable consumable) {
            int id = consumable.getConsumableId() != null ? consumable.getConsumableId() : nextId++;
            Consumable copy = new Consumable(id, consumable.getName(), consumable.getUnit(),
                    consumable.getCreditValuePerUnit(), consumable.getReorderLevel());
            store.put(id, copy);
            return copy;
        }
    }

    private static class FakeDonationDao implements DonationDao {
        final List<Donation> donations = new ArrayList<>();
        private int nextId = 1;

        @Override
        public Donation add(Donation donation) {
            Donation saved = new Donation(nextId++, donation.getConsumableId(),
                    donation.getUserId(), donation.getQuantity(), donation.getDonatedAt());
            donations.add(saved);
            return saved;
        }

        @Override
        public List<Donation> findByConsumable(int consumableId) {
            return donations.stream()
                    .filter(d -> d.getConsumableId() == consumableId)
                    .toList();
        }

        @Override
        public BigDecimal getTotalDonated(int consumableId) {
            return donations.stream()
                    .filter(d -> d.getConsumableId() == consumableId)
                    .map(Donation::getQuantity)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    private static class FakeUsageDao implements ConsumableUsageDao {
        final List<ConsumableUsage> usages = new ArrayList<>();
        private int nextId = 1;

        @Override
        public ConsumableUsage add(ConsumableUsage usage) {
            ConsumableUsage saved = new ConsumableUsage(nextId++, usage.getConsumableId(),
                    usage.getUserId(), usage.getSessionId(), usage.getQuantity(), usage.getUsedAt());
            usages.add(saved);
            return saved;
        }

        @Override
        public List<ConsumableUsage> findBySession(int sessionId) {
            return usages.stream()
                    .filter(u -> u.getSessionId() != null && u.getSessionId() == sessionId)
                    .toList();
        }

        @Override
        public BigDecimal getTotalUsed(int consumableId) {
            return usages.stream()
                    .filter(u -> u.getConsumableId() == consumableId)
                    .map(ConsumableUsage::getQuantity)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }

        @Override
        public BigDecimal getUsageSince(int consumableId, LocalDateTime since) {
            return usages.stream()
                    .filter(u -> u.getConsumableId() == consumableId)
                    .filter(u -> !u.getUsedAt().isBefore(since))
                    .map(ConsumableUsage::getQuantity)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
        }
    }

    private record LedgerCall(int userId, TransactionSource source,
                              BigDecimal units, BigDecimal unitRate, String description) { }

    private static class RecordingLedger extends LedgerBusinessLogic {
        final List<LedgerCall> calls = new ArrayList<>();

        RecordingLedger() {
            super(new NoOpTransactionDao());
        }

        @Override
        public Transaction record(int userId, TransactionSource source, BigDecimal units,
                                  BigDecimal unitRate, String description) {
            calls.add(new LedgerCall(userId, source, units, unitRate, description));
            return new Transaction(1, userId, TransactionType.CREDIT, source,
                    units.multiply(unitRate), description, LocalDateTime.now());
        }
    }

    private static class NoOpTransactionDao implements TransactionDao {
        @Override
        public Transaction add(Transaction transaction) {
            return transaction;
        }

        @Override
        public Transaction findById(int transactionId) {
            return null;
        }

        @Override
        public List<Transaction> findByUser(int userId) {
            return List.of();
        }

        @Override
        public List<Transaction> findByUserAndMonth(int userId, YearMonth month) {
            return List.of();
        }
    }
}
