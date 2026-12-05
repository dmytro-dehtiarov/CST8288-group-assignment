package cst8288.group1.ckc.presentation.equipment;

import static org.junit.jupiter.api.Assertions.*;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.equipment.EquipmentBusinessLogic;
import cst8288.group1.ckc.presentation.CurrentUser;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentStatusLineDTO;
import cst8288.group1.ckc.transferobjects.equipment.UsageSessionDTO;
import cst8288.group1.ckc.transferobjects.user.User;
import jakarta.servlet.http.HttpServletRequest;
import java.lang.reflect.Proxy;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

/** Tests equipment session presentation actions with a fake business service.
 * @author Andrew Caelan Roberge-Toll
 */
class EquipmentSessionActionsTest {
    @Test
    void sessionsLoadsCurrentUsersSessionsAndEquipmentCategories() throws Exception {
        FakeEquipmentLogic logic = new FakeEquipmentLogic();
        Map<String, Object> attributes = new HashMap<>();
        assertEquals("equipment/sessions", EquipmentSessionActions.loadSessions(request(Map.of(), attributes), logic));
        assertEquals(1, logic.userId);
        assertEquals(List.of(logic.session), attributes.get("activeSessions"));
        assertEquals(Map.of(12, EquipmentCategory.OVEN), attributes.get("equipmentCategories"));
        assertEquals(List.of(logic.reportLine), attributes.get("equipmentStatusReport"));
        assertEquals(List.of(logic.equipment), attributes.get("availableEquipment"));
        assertEquals("Equipment sessions", attributes.get("title"));
    }

    @Test
    void availableEquipmentExcludesInUseAndMaintenance() throws Exception {
        FakeEquipmentLogic logic = new FakeEquipmentLogic();
        EquipmentDTO inUse = new EquipmentDTO();
        inUse.setEquipmentId(13);
        inUse.setStatus(EquipmentStatus.IN_USE);
        EquipmentDTO maintenance = new EquipmentDTO();
        maintenance.setEquipmentId(14);
        maintenance.setStatus(EquipmentStatus.DOWN_FOR_MAINTENANCE);
        logic.allEquipment = List.of(logic.equipment, inUse, maintenance);
        Map<String, Object> attributes = new HashMap<>();

        EquipmentSessionActions.loadSessions(request(Map.of(), attributes), logic);
        assertEquals(List.of(logic.equipment), attributes.get("availableEquipment"));
        logic.allEquipment = List.of(inUse, maintenance);
        EquipmentSessionActions.loadSessions(request(Map.of(), attributes), logic);
        assertEquals(List.of(), attributes.get("availableEquipment"));
    }

    @Test
    void checkInPassesCurrentUserAndEquipmentAndRedirects() throws Exception {
        FakeEquipmentLogic logic = new FakeEquipmentLogic();
        assertEquals("redirect:/app/equipment/sessions?done=checkedin",
                EquipmentSessionActions.performCheckIn(request(Map.of("equipmentId", "12"), new HashMap<>()), logic));
        assertEquals(1, logic.userId);
        assertEquals(12, logic.equipmentId);
    }

    @Test
    void checkoutPassesCurrentUserAndSessionAndRedirects() throws Exception {
        FakeEquipmentLogic logic = new FakeEquipmentLogic();
        assertEquals("redirect:/app/equipment/sessions?done=checkedout",
                EquipmentSessionActions.performCheckOut(request(Map.of("sessionId", "42"), new HashMap<>()), logic));
        assertEquals(1, logic.userId);
        assertEquals(42, logic.sessionId);
    }

    @Test
    void businessValidationFailureReloadsSessionsAndPreservesError() throws Exception {
        FakeEquipmentLogic logic = new FakeEquipmentLogic();
        logic.reject = true;
        Map<String, Object> attributes = new HashMap<>();
        assertEquals("equipment/sessions", EquipmentSessionActions.performCheckIn(
                request(Map.of("equipmentId", "12"), attributes), logic));
        assertEquals("Equipment unavailable", attributes.get("error"));
        assertEquals(List.of(logic.session), attributes.get("activeSessions"));
        assertEquals(Map.of(12, EquipmentCategory.OVEN), attributes.get("equipmentCategories"));
        assertEquals(List.of(logic.reportLine), attributes.get("equipmentStatusReport"));
        assertEquals(List.of(logic.equipment), attributes.get("availableEquipment"));
    }

    @Test
    void checkoutRejectsAnotherUsersSessionAndReloadsPage() throws Exception {
        FakeEquipmentLogic logic = new FakeEquipmentLogic();
        Map<String, Object> attributes = new HashMap<>();
        assertEquals("equipment/sessions", EquipmentSessionActions.performCheckOut(
                request(Map.of("sessionId", "99"), attributes), logic));
        assertEquals("Active session not found for this user.", attributes.get("error"));
        assertEquals(List.of(logic.session), attributes.get("activeSessions"));
    }

    @Test
    void invalidFormInputsDoNotInvokeCheckInOrCheckout() throws Exception {
        FakeEquipmentLogic logic = new FakeEquipmentLogic();
        Map<String, Object> attributes = new HashMap<>();
        EquipmentSessionActions.performCheckIn(request(Map.of("equipmentId", "bad"), attributes), logic);
        assertEquals("Equipment id must be a whole number", attributes.get("error"));
        assertEquals(0, logic.equipmentId);
        attributes.clear();
        EquipmentSessionActions.performCheckOut(request(Map.of(), attributes), logic);
        assertEquals("Session id is required", attributes.get("error"));
        assertEquals(0, logic.sessionId);
    }

    private static HttpServletRequest request(Map<String, String> params, Map<String, Object> attributes) {
        return (HttpServletRequest) Proxy.newProxyInstance(HttpServletRequest.class.getClassLoader(),
                new Class<?>[]{HttpServletRequest.class}, (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "getParameter": return params.get((String) args[0]);
                        case "setAttribute": attributes.put((String) args[0], args[1]); return null;
                        case "getSession": return session();
                        default: throw new UnsupportedOperationException(method.getName());
                    }
                });
    }

    private static class FakeEquipmentLogic extends EquipmentBusinessLogic {
        int userId;
        int equipmentId;
        int sessionId;
        boolean reject;
        final UsageSessionDTO session = new UsageSessionDTO();
        final EquipmentDTO equipment = new EquipmentDTO();
        final EquipmentStatusLineDTO reportLine = new EquipmentStatusLineDTO();
        List<EquipmentDTO> allEquipment = List.of(equipment);

        FakeEquipmentLogic() {
            super(null, null, null, null, null);
            session.setSessionId(42);
            session.setEquipmentId(12);
            session.setUserId(1);
            session.setCheckInAt(LocalDateTime.of(2026, 12, 1, 10, 0));
            equipment.setEquipmentId(12);
            equipment.setCategory(EquipmentCategory.OVEN);
            equipment.setStatus(EquipmentStatus.AVAILABLE);
        }
        @Override
        public List<UsageSessionDTO> findActiveSession(int userId) {
            this.userId = userId;
            return List.of(session);
        }
        @Override
        public List<EquipmentDTO> getAllEquipment() { return allEquipment; }
        @Override
        public List<EquipmentStatusLineDTO> getStatusReport() { return List.of(reportLine); }
        @Override
        public UsageSessionDTO checkIn(int userId, int equipmentId) throws ValidationException {
            this.userId = userId;
            this.equipmentId = equipmentId;
            if (reject) throw new ValidationException("Equipment unavailable");
            return session;
        }
        @Override
        public void checkOut(int userId, int sessionId) throws ValidationException {
            this.userId = userId;
            this.sessionId = sessionId;
            if (sessionId != session.getSessionId()) {
                throw new ValidationException("Active session not found for this user.");
            }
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
