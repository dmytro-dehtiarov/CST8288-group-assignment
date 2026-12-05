package cst8288.group1.ckc.presentation.equipment;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import cst8288.group1.ckc.presentation.Routes;
import org.junit.jupiter.api.Test;

/** Checks the equipment registration routes and their HTTP methods.
 * @author Andrew Caelan Roberge-Toll
 */
class EquipmentRoutesTest {
    @Test
    void registrationFormRouteExists() {
        assertNotNull(Routes.find("GET", "/equipment/register"));
    }

    @Test
    void registerRouteExists() {
        assertNotNull(Routes.find("POST", "/equipment/register"));
    }

    @Test
    void sessionRoutesUseExpectedMethods() {
        assertNotNull(Routes.find("GET", "/equipment/sessions"));
        assertNotNull(Routes.find("POST", "/equipment/checkin"));
        assertNotNull(Routes.find("POST", "/equipment/checkout"));
        assertNull(Routes.find("GET", "/equipment/checkin"));
        assertNull(Routes.find("GET", "/equipment/checkout"));
    }
    @Test
    void registrationDoesNotAcceptDelete() {
        assertNull(Routes.find("DELETE", "/equipment/register"));
    }
}
