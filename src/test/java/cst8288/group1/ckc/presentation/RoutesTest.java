package cst8288.group1.ckc.presentation;

import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.user.KitchenTech;
import cst8288.group1.ckc.transferobjects.user.Trainer;
import cst8288.group1.ckc.transferobjects.user.User;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for {@link Routes}.
 *
 * @author Dmytro Dehtiarov
 */
class RoutesTest {

    @Test
    void rootRouteExists() {
        assertNotNull(Routes.find("GET", "/"));
    }

    @Test
    void missingPathInfoMeansRoot() {
        assertNotNull(Routes.find("GET", null));
    }

    @Test
    void unknownRouteIsNotFound() {
        assertNull(Routes.find("GET", "/something"));
    }

    @Test
    void methodIsPartOfTheRoute() {
        assertNull(Routes.find("POST", "/"));
    }

    @Test
    void devLoginRouteExistsWithoutQueryParametersInPath() {
        assertNotNull(Routes.find("GET", "/dev-login"));
        assertNull(Routes.find("GET", "/dev-login?user=3"));
    }

    @Test
    void trainingIsForTrainersOnly() {
        Routes.Route route = Routes.find("GET", "/training");
        assertTrue(route.allowed().test(new Trainer("Tara", "t@ckc.test", "x")));
        assertFalse(route.allowed().test(new User("Alice", "a@ckc.test", "x", Role.MEMBER)));
        assertFalse(route.allowed().test(new KitchenTech("Ken", "k@ckc.test", "x")));
    }

    @Test
    void maintenanceIsForKitchenTechsOnly() {
        Routes.Route route = Routes.find("GET", "/maintenance");
        assertTrue(route.allowed().test(new KitchenTech("Ken", "k@ckc.test", "x")));
        assertFalse(route.allowed().test(new Trainer("Tara", "t@ckc.test", "x")));
    }

    @Test
    void maintenanceReportIsForStaff() {
        Routes.Route route = Routes.find("GET", "/maintenance/report");
        assertTrue(route.allowed().test(new Trainer("Tara", "t@ckc.test", "x")));
        assertTrue(route.allowed().test(new KitchenTech("Ken", "k@ckc.test", "x")));
        assertFalse(route.allowed().test(new User("Alice", "a@ckc.test", "x", Role.MEMBER)));
    }

    @Test
    void loginAndRegisterRoutesExist() {
        assertNotNull(Routes.find("POST", "/login"));
        assertNotNull(Routes.find("GET", "/register"));
        assertNotNull(Routes.find("POST", "/register"));
    }
}