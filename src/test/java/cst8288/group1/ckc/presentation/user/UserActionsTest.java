package cst8288.group1.ckc.presentation.user;

import cst8288.group1.ckc.dataaccess.DatabaseTest;
import cst8288.group1.ckc.presentation.AppServices;
import cst8288.group1.ckc.presentation.CurrentUser;
import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.user.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Tests login and registration against the database.
 *
 * @author Dmytro Dehtiarov
 */
class UserActionsTest extends DatabaseTest {

    private static final String PASSWORD = "password123";

    private final Map<String, Object> attributes = new HashMap<>();
    private final Map<String, Object> session = new HashMap<>();

    @Test
    void loginWithCorrectPasswordPutsUserInSession() throws Exception {
        AppServices.USERS.register("Alice", "alice@test.test", PASSWORD, Role.MEMBER);

        String result = UserActions.login(request(Map.of("email", "alice@test.test", "password", PASSWORD)), null);

        assertEquals("redirect:/app/", result);
        assertEquals("alice@test.test", ((User) session.get(CurrentUser.SESSION_KEY)).getEmail());
    }

    @Test
    void loginWithWrongPasswordShowsErrorAndLeavesSessionEmpty() throws Exception {
        AppServices.USERS.register("Alice", "alice@test.test", PASSWORD, Role.MEMBER);

        String result = UserActions.login(request(Map.of("email", "alice@test.test", "password", "wrong-one")), null);

        assertEquals("user/login", result);
        assertEquals("Invalid email or password", attributes.get("error"));
        assertTrue(session.isEmpty());
    }

    @Test
    void registerCreatesMemberAndLogsIn() throws Exception {
        String result = UserActions.register(request(Map.of(
                "name", "Bob", "email", "bob@test.test", "password", PASSWORD, "role", "KITCHEN_TECH")), null);

        assertEquals("redirect:/app/", result);
        User user = (User) session.get(CurrentUser.SESSION_KEY);
        assertEquals(Role.KITCHEN_TECH, user.getRole());
    }

    @Test
    void registerWithTakenEmailShowsErrorAndDoesNotLogIn() throws Exception {
        AppServices.USERS.register("Alice", "alice@test.test", PASSWORD, Role.MEMBER);

        String result = UserActions.register(request(Map.of(
                "name", "Other", "email", "alice@test.test", "password", PASSWORD, "role", "MEMBER")), null);

        assertEquals("user/register", result);
        assertEquals("Email is already in use", attributes.get("error"));
        assertTrue(session.isEmpty());
    }

    @Test
    void registerWithUnknownRoleShowsErrorAndDoesNotLogIn() throws Exception {
        String result = UserActions.register(request(Map.of(
                "name", "Bob", "email", "bob@test.test", "password", PASSWORD, "role", "ADMIN")), null);

        assertEquals("user/register", result);
        assertEquals("Role has an unknown value", attributes.get("error"));
        assertTrue(session.isEmpty());
    }

    // I fake only what the actions and CurrentUser call; anything else fails loudly
    private HttpServletRequest request(Map<String, String> params) {
        HttpSession fakeSession = (HttpSession) Proxy.newProxyInstance(
                HttpSession.class.getClassLoader(), new Class<?>[]{HttpSession.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "setAttribute" -> { session.put((String) args[0], args[1]); yield null; }
                    case "getAttribute" -> session.get((String) args[0]);
                    default -> throw new UnsupportedOperationException(method.getName());
                });
        return (HttpServletRequest) Proxy.newProxyInstance(
                HttpServletRequest.class.getClassLoader(), new Class<?>[]{HttpServletRequest.class},
                (proxy, method, args) -> switch (method.getName()) {
                    case "getParameter" -> params.get((String) args[0]);
                    case "setAttribute" -> { attributes.put((String) args[0], args[1]); yield null; }
                    case "getSession" -> fakeSession;
                    case "changeSessionId" -> "new-id";
                    default -> throw new UnsupportedOperationException(method.getName());
                });
    }
}