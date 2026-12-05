package cst8288.group1.ckc.presentation.ledger;

import static org.junit.jupiter.api.Assertions.assertNotNull;

import cst8288.group1.ckc.presentation.Routes;
import org.junit.jupiter.api.Test;

/**
 * Checks that ledger routes are registered with the right paths.
 *
 * @author Dmytro Dehtiarov
 */
class LedgerRoutesTest {

    @Test
    void statementRouteExists() {
        assertNotNull(Routes.find("GET", "/ledger/statement"));
    }

    @Test
    void payRouteExists() {
        assertNotNull(Routes.find("POST", "/ledger/pay"));
    }
}
