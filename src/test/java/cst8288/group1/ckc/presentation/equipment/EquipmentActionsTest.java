package cst8288.group1.ckc.presentation.equipment;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.dataaccess.DatabaseTest;
import cst8288.group1.ckc.presentation.CurrentUser;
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
        assertTrue(((Map<?, ?>) attributes.get("equipmentCategories")).isEmpty());
    }

    @Test
    void invalidCheckInAndCheckoutReloadSessionsWithErrors() throws Exception {
        Map<String, Object> attributes = new HashMap<>();
        assertEquals("equipment/sessions", EquipmentSessionActions.checkIn(
                request(Map.of("equipmentId", "bad"), attributes), null));
        assertEquals("Equipment id must be a whole number", attributes.get("error"));
        assertTrue(((List<?>) attributes.get("activeSessions")).isEmpty());

        attributes.clear();
        assertEquals("equipment/sessions", EquipmentSessionActions.checkOut(
                request(Map.of("sessionId", "bad"), attributes), null));
        assertEquals("Session id must be a whole number", attributes.get("error"));
        assertTrue(((List<?>) attributes.get("activeSessions")).isEmpty());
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
