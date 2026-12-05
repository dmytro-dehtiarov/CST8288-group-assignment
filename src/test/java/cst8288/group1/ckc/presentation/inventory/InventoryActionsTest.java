package cst8288.group1.ckc.presentation.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.equipment.EquipmentBusinessLogic;
import cst8288.group1.ckc.business.inventory.InventoryBusinessLogic;
import cst8288.group1.ckc.business.ledger.LedgerBusinessLogic;
import cst8288.group1.ckc.dataaccess.inventory.ConsumableDao;
import cst8288.group1.ckc.dataaccess.inventory.ConsumableUsageDao;
import cst8288.group1.ckc.dataaccess.inventory.DonationDao;
import cst8288.group1.ckc.dataaccess.ledger.TransactionDao;
import cst8288.group1.ckc.presentation.CurrentUser;
import cst8288.group1.ckc.transferobjects.enums.ConsumableUnit;
import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.equipment.UsageSessionDTO;
import cst8288.group1.ckc.transferobjects.inventory.Consumable;
import cst8288.group1.ckc.transferobjects.inventory.ConsumableUsage;
import cst8288.group1.ckc.transferobjects.inventory.Donation;
import cst8288.group1.ckc.transferobjects.inventory.InventoryReportLine;
import cst8288.group1.ckc.transferobjects.ledger.Transaction;
import cst8288.group1.ckc.transferobjects.user.User;
import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link InventoryActions} using fake business logic services.
 *
 * @author Sam Corbett
 */
class InventoryActionsTest {

    @Test
    void indexLoadsInventoryItemsAndReturnsInventoryView() throws Exception {
        FakeInventoryLogic inventoryLogic = new FakeInventoryLogic();
        Map<String, Object> attributes = new HashMap<>();

        String view = InventoryActions.loadInventory(request(Map.of(), attributes), inventoryLogic);

        assertEquals("inventory/inventory", view);
        assertEquals("Inventory", attributes.get("title"));
        assertEquals(inventoryLogic.reportLines, attributes.get("items"));
    }

    @Test
    void donateValidInputCallsLogicAndRedirects() throws Exception {
        FakeInventoryLogic inventoryLogic = new FakeInventoryLogic();
        Map<String, Object> attributes = new HashMap<>();

        String view = InventoryActions.performDonate(
                request(Map.of("consumableId", "1", "quantity", "5.50"), attributes),
                inventoryLogic);

        assertEquals("redirect:/app/inventory?done=donated", view);
        assertEquals(1, inventoryLogic.lastUserId);
        assertEquals(1, inventoryLogic.lastConsumableId);
        assertEquals(new BigDecimal("5.50"), inventoryLogic.lastQuantity);
    }

    @Test
    void donateInvalidInputSetsErrorAndReturnsInventoryView() throws Exception {
        FakeInventoryLogic inventoryLogic = new FakeInventoryLogic();
        Map<String, Object> attributes = new HashMap<>();

        String view = InventoryActions.performDonate(
                request(Map.of("consumableId", "1", "quantity", "-3"), attributes),
                inventoryLogic);

        assertEquals("inventory/inventory", view);
        assertEquals("Quantity must be greater than 0", attributes.get("error"));
        assertEquals(0, inventoryLogic.lastConsumableId);
    }

    @Test
    void usePassesActiveSessionIdFromEquipmentAndRedirects() throws Exception {
        FakeInventoryLogic inventoryLogic = new FakeInventoryLogic();
        FakeEquipmentLogic equipmentLogic = new FakeEquipmentLogic(42);
        Map<String, Object> attributes = new HashMap<>();

        String view = InventoryActions.performUse(
                request(Map.of("consumableId", "2", "quantity", "1.25"), attributes),
                inventoryLogic, equipmentLogic);

        assertEquals("redirect:/app/inventory?done=used", view);
        assertEquals(1, inventoryLogic.lastUserId);
        assertEquals(2, inventoryLogic.lastConsumableId);
        assertEquals(new BigDecimal("1.25"), inventoryLogic.lastQuantity);
        assertEquals(42, inventoryLogic.lastSessionId);
    }

    @Test
    void usePassesNullSessionIdWhenUserHasNoActiveSession() throws Exception {
        FakeInventoryLogic inventoryLogic = new FakeInventoryLogic();
        FakeEquipmentLogic equipmentLogic = new FakeEquipmentLogic(null);
        Map<String, Object> attributes = new HashMap<>();

        String view = InventoryActions.performUse(
                request(Map.of("consumableId", "2", "quantity", "1.25"), attributes),
                inventoryLogic, equipmentLogic);

        assertEquals("redirect:/app/inventory?done=used", view);
        assertNull(inventoryLogic.lastSessionId);
    }

    @Test
    void useValidationFailureReloadsInventoryWithError() throws Exception {
        FakeInventoryLogic inventoryLogic = new FakeInventoryLogic();
        inventoryLogic.rejectUseMessage = "Insufficient stock";
        FakeEquipmentLogic equipmentLogic = new FakeEquipmentLogic(null);
        Map<String, Object> attributes = new HashMap<>();

        String view = InventoryActions.performUse(
                request(Map.of("consumableId", "2", "quantity", "50"), attributes),
                inventoryLogic, equipmentLogic);

        assertEquals("inventory/inventory", view);
        assertEquals("Insufficient stock", attributes.get("error"));
        assertEquals(inventoryLogic.reportLines, attributes.get("items"));
    }

    @Test
    void reportLoadsReportLinesAndReturnsReportView() throws Exception {
        FakeInventoryLogic inventoryLogic = new FakeInventoryLogic();
        Map<String, Object> attributes = new HashMap<>();

        String view = InventoryActions.loadReport(request(Map.of(), attributes), inventoryLogic);

        assertEquals("inventory/report", view);
        assertEquals("Inventory report", attributes.get("title"));
        assertEquals(inventoryLogic.reportLines, attributes.get("report"));
    }

    private static HttpServletRequest request(Map<String, String> params,
                                            Map<String, Object> attributes) {
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getParameter" -> params.get((String) args[0]);
                    case "setAttribute" -> {
                        attributes.put((String) args[0], args[1]);
                        yield null;
                    }
                    case "getSession" -> session();
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }

    private static class FakeInventoryLogic extends InventoryBusinessLogic {
        int lastUserId;
        int lastConsumableId;
        BigDecimal lastQuantity;
        Integer lastSessionId;
        String rejectUseMessage;

        final List<InventoryReportLine> reportLines = List.of(
                new InventoryReportLine(1, "Flour", ConsumableUnit.KG,
                        new BigDecimal("15.00"), new BigDecimal("20.00"),
                        new BigDecimal("1.50"), new BigDecimal("1.00"),
                        new BigDecimal("15.0")));

        FakeInventoryLogic() {
            super(new StubConsumableDao(), new StubDonationDao(), new StubUsageDao(),
                    new LedgerBusinessLogic(new StubTransactionDao()));
        }

        @Override
        public Donation donate(int userId, int consumableId, BigDecimal quantity) {
            this.lastUserId = userId;
            this.lastConsumableId = consumableId;
            this.lastQuantity = quantity;
            return new Donation(1, consumableId, userId, quantity, LocalDateTime.now());
        }

        @Override
        public ConsumableUsage use(int userId, int consumableId, BigDecimal quantity,
                                   Integer sessionId) throws ValidationException {
            if (rejectUseMessage != null) {
                throw new ValidationException(rejectUseMessage);
            }
            this.lastUserId = userId;
            this.lastConsumableId = consumableId;
            this.lastQuantity = quantity;
            this.lastSessionId = sessionId;
            return new ConsumableUsage(1, consumableId, userId, sessionId,
                    quantity, LocalDateTime.now());
        }

        @Override
        public List<InventoryReportLine> getInventoryReport() {
            return reportLines;
        }
    }

    private static class FakeEquipmentLogic extends EquipmentBusinessLogic {
        private final Integer activeSessionId;

        FakeEquipmentLogic(Integer activeSessionId) {
            super(null, null, null, null, null);
            this.activeSessionId = activeSessionId;
        }

        @Override
        public List<UsageSessionDTO> findActiveSession(int userId) {
            if (activeSessionId == null) {
                return List.of();
            }
            UsageSessionDTO dto = new UsageSessionDTO();
            dto.setSessionId(activeSessionId);
            dto.setUserId(userId);
            return List.of(dto);
        }
    }

    private static class StubConsumableDao implements ConsumableDao {
        @Override public List<Consumable> findAll() { return List.of(); }
        @Override public Consumable findById(int consumableId) { return null; }
        @Override public Consumable add(Consumable consumable) { return consumable; }
    }

    private static class StubDonationDao implements DonationDao {
        @Override public Donation add(Donation donation) { return donation; }
        @Override public List<Donation> findByConsumable(int consumableId) { return List.of(); }
        @Override public BigDecimal getTotalDonated(int consumableId) { return BigDecimal.ZERO; }
    }

    private static class StubUsageDao implements ConsumableUsageDao {
        @Override public ConsumableUsage add(ConsumableUsage usage) { return usage; }
        @Override public List<ConsumableUsage> findBySession(int sessionId) { return List.of(); }
        @Override public BigDecimal getTotalUsed(int consumableId) { return BigDecimal.ZERO; }
        @Override public BigDecimal getUsageSince(int consumableId, LocalDateTime since) {
            return BigDecimal.ZERO;
        }
    }

    private static class StubTransactionDao implements TransactionDao {
        @Override public Transaction add(Transaction transaction) { return transaction; }
        @Override public Transaction findById(int transactionId) { return null; }
        @Override public List<Transaction> findByUser(int userId) { return List.of(); }
        @Override public List<Transaction> findByUserAndMonth(int userId, YearMonth month) {
            return List.of();
        }
    }

    // I log in as user 1 because the assertions above expect the actions to pass that id along
    private static final User TEST_USER = new User(1, "Test Member", "member@test.test", "x", Role.MEMBER, null);

    private static HttpSession session() {
        return (HttpSession) Proxy.newProxyInstance(HttpSession.class.getClassLoader(),
                new Class<?>[]{HttpSession.class},
                (proxy, method, args) -> "getAttribute".equals(method.getName())
                        && CurrentUser.SESSION_KEY.equals(args[0]) ? TEST_USER : null);
    }
}
