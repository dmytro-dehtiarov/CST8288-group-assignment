package cst8288.group1.ckc.presentation.training;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import cst8288.group1.ckc.presentation.Routes;
import org.junit.jupiter.api.Test;

/**
 * Checks that training routes are registered with the right paths.
 *
 * @author Dmytro Dehtiarov
 */
class TrainingRoutesTest {

    @Test
    void listRouteExists() {
        assertNotNull(Routes.find("GET", "/training"));
    }

    @Test
    void newSessionRouteExists() {
        assertNotNull(Routes.find("GET", "/training/new"));
    }

    @Test
    void scheduleRouteExists() {
        assertNotNull(Routes.find("POST", "/training/schedule"));
    }

    @Test
    void attendanceRouteExists() {
        assertNotNull(Routes.find("POST", "/training/attendance"));
    }
}
