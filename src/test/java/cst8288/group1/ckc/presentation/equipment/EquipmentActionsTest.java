package cst8288.group1.ckc.presentation.equipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.dataaccess.DatabaseTest;
import cst8288.group1.ckc.presentation.CurrentUser;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentStatusLineDTO;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import cst8288.group1.ckc.transferobjects.user.User;
import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

/** Checks registration actions against the equipment database.
 * @author Andrew Caelan Roberge-Toll
 */
class EquipmentActionsTest extends DatabaseTest {
    @Test
    void formProvidesCategoriesAndEquipment() throws Exception {
        Map<String, Object> attributes = new HashMap<>();
        HttpServletRequest request = request(Map.of(), attributes);

        assertEquals("equipment/registerequipment", EquipmentActions.registrationForm(request, null));
        assertEquals("Register equipment", attributes.get("title"));
        assertEquals(List.of(EquipmentCategory.values()), List.of((EquipmentCategory[]) attributes.get("categories")));
        assertTrue(((List<?>) attributes.get("equipment")).isEmpty());
    }

    @Test
    void registrationRedirectsAndAppearsOnNextGet() throws Exception {
        Map<String, String> fields = validFields();
        assertEquals("redirect:/app/equipment/register?registered=1",
                EquipmentActions.register(request(fields, new HashMap<>()), null));

        Map<String, Object> attributes = new HashMap<>();
        EquipmentActions.registrationForm(request(Map.of(), attributes), null);
        List<?> equipment = (List<?>) attributes.get("equipment");
        assertEquals(1, equipment.size());
        EquipmentDTO item = (EquipmentDTO) equipment.get(0);
        assertEquals("OVN-123", item.getAssetTag());
        assertEquals("Rational", item.getMake());
        assertEquals("iCombi", item.getModel());
        assertEquals(EquipmentCategory.OVEN, item.getCategory());
        assertEquals(0, item.getCreditRatePerHour().compareTo(new java.math.BigDecimal("12.50")));
        assertEquals(500, item.getMaintenanceThresholdHours());
    }

    @Test
    void invalidRegistrationRedisplaysFormAndDoesNotSave() throws Exception {
        Map<String, String> fields = validFields();
        fields.put("creditRatePerHour", "invalid");
        Map<String, Object> attributes = new HashMap<>();

        assertEquals("equipment/registerequipment", EquipmentActions.register(request(fields, attributes), null));
        assertEquals("Credit rate per hour must be a number", attributes.get("error"));
        assertTrue(((List<?>) attributes.get("equipment")).isEmpty());
        assertEquals(EquipmentCategory.values().length, ((EquipmentCategory[]) attributes.get("categories")).length);
    }

    @Test
    void sessionsPageLoadsEmptySessionsAndCategories() throws Exception {
        Map<String, Object> attributes = new HashMap<>();
        assertEquals("equipment/sessions", EquipmentSessionActions.sessions(request(Map.of(), attributes), null));
        assertTrue(((List<?>) attributes.get("activeSessions")).isEmpty());
        assertTrue(((List<?>) attributes.get("equipmentStatusReport")).isEmpty());
        assertTrue(((Map<?, ?>) attributes.get("equipmentCategories")).isEmpty());
    }

    @Test
    void invalidCheckInAndCheckoutReloadSessionsWithErrors() throws Exception {
        Map<String, Object> attributes = new HashMap<>();
        assertEquals("equipment/sessions", EquipmentSessionActions.checkIn(
                request(Map.of("equipmentId", "bad"), attributes), null));
        assertEquals("Equipment id must be a whole number", attributes.get("error"));
        assertTrue(((List<?>) attributes.get("activeSessions")).isEmpty());
        assertTrue(((List<?>) attributes.get("equipmentStatusReport")).isEmpty());

        attributes.clear();
        assertEquals("equipment/sessions", EquipmentSessionActions.checkOut(
                request(Map.of("sessionId", "bad"), attributes), null));
        assertEquals("Session id must be a whole number", attributes.get("error"));
        assertTrue(((List<?>) attributes.get("activeSessions")).isEmpty());
        assertTrue(((List<?>) attributes.get("equipmentStatusReport")).isEmpty());
    }
    @Test
    void sessionsPageReceivesPopulatedReportFromDatabase() throws Exception {
        try (java.sql.Statement statement = DataSource.INSTANCE.getConnection().createStatement()) {
            statement.executeUpdate("INSERT INTO users (user_id, name, email, password_hash) VALUES (1, 'Alice', 'alice@example.com', 'x')");
            statement.executeUpdate("INSERT INTO equipment (equipment_id, asset_tag, make, model, category, credit_rate_per_hour, status, maintenance_threshold_hours) VALUES (1, 'OVN-1', 'Rational', 'iCombi', 'OVEN', 12, 'IN_USE', 500)");
            statement.executeUpdate("INSERT INTO usage_sessions (session_id, equipment_id, user_id, check_in_at) VALUES (1, 1, 1, CURRENT_TIMESTAMP - INTERVAL 10 MINUTE)");
            statement.executeUpdate("INSERT INTO consumables (consumable_id, name, unit, credit_value_per_unit, reorder_level) VALUES (1, 'Flour', 'KG', 1, 0)");
            statement.executeUpdate("INSERT INTO consumable_usages (consumable_id, user_id, session_id, quantity) VALUES (1, 1, 1, 1)");
        }
        Map<String, Object> attributes = new HashMap<>();
        assertEquals("equipment/sessions", EquipmentSessionActions.sessions(request(Map.of(), attributes), null));
        List<?> report = (List<?>) attributes.get("equipmentStatusReport");
        assertEquals(1, report.size());
        EquipmentStatusLineDTO line = (EquipmentStatusLineDTO) report.get(0);
        assertEquals("iCombi", line.getEquipment().getModel());
        assertEquals("Alice", line.getCurrentUserName());
        assertTrue(line.getElapsedMinutes() >= 10);
        assertEquals("Flour", line.getConsumablesUsed().get(0).getName());
    }

    private static Map<String, String> validFields() {
        return new HashMap<>(Map.of("assetTag", "OVN-123", "make", "Rational", "model", "iCombi",
                "category", "OVEN", "creditRatePerHour", "12.50", "maintenanceThresholdHours", "500"));
    }

    private static HttpServletRequest request(Map<String, String> fields, Map<String, Object> attributes) {
        return (HttpServletRequest) Proxy.newProxyInstance(HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getParameter": return fields.get((String) args[0]);
                        case "setAttribute": attributes.put((String) args[0], args[1]); return null;
                        case "getSession": return session();
                        default: throw new UnsupportedOperationException(method.getName());
                    }
                });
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
