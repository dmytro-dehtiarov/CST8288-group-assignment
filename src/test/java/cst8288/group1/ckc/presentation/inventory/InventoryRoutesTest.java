package cst8288.group1.ckc.presentation.inventory;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import cst8288.group1.ckc.presentation.Routes;
import org.junit.jupiter.api.Test;

/**
 * Checks that the inventory pages are registered in {@link Routes} with the right HTTP method.
 *
 * @author Sam Corbett
 */
class InventoryRoutesTest {

    @Test
    void indexRouteExists() {
        assertNotNull(Routes.find("GET", "/inventory"));
    }

    @Test
    void donateRouteExists() {
        assertNotNull(Routes.find("POST", "/inventory/donate"));
    }

    @Test
    void useRouteExists() {
        assertNotNull(Routes.find("POST", "/inventory/use"));
    }

    @Test
    void reportRouteExists() {
        assertNotNull(Routes.find("GET", "/inventory/report"));
    }

    @Test
    void donateIsNotAGetRoute() {
        assertNull(Routes.find("GET", "/inventory/donate"));
    }

    @Test
    void useIsNotAGetRoute() {
        assertNull(Routes.find("GET", "/inventory/use"));
    }
}
