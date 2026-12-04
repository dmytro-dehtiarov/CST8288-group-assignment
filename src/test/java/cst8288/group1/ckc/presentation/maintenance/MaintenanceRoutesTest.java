package cst8288.group1.ckc.presentation.maintenance;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import cst8288.group1.ckc.presentation.Routes;
import org.junit.jupiter.api.Test;

/**
 * Checks that the maintenance pages are registered in {@link Routes} with the right HTTP method.
 *
 * @author Othman Slassi
 */
class MaintenanceRoutesTest {

    @Test
    void listRouteExists() {
        assertNotNull(Routes.find("GET", "/maintenance"));
    }

    @Test
    void scheduleRouteExists() {
        assertNotNull(Routes.find("POST", "/maintenance/schedule"));
    }

    @Test
    void takeRouteExists() {
        assertNotNull(Routes.find("POST", "/maintenance/take"));
    }

    @Test
    void completeRouteExists() {
        assertNotNull(Routes.find("POST", "/maintenance/complete"));
    }

    @Test
    void reportRouteExists() {
        assertNotNull(Routes.find("GET", "/maintenance/report"));
    }

    @Test
    void completeIsNotAGetRoute() {
        assertNull(Routes.find("GET", "/maintenance/complete"));
    }
}
