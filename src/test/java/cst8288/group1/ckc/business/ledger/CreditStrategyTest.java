package cst8288.group1.ckc.business.ledger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

/**
 * Tests amount calculation and transaction types for ledger credit strategies.
 *
 * @author Dmytro Dehtiarov
 */
class CreditStrategyTest {

    @Test
    void perUnitCalculatesQuantityTimesRate() throws ValidationException {
        PerUnitStrategy strategy = new PerUnitStrategy(TransactionType.CREDIT);

        assertAmount("24", strategy.amount(new BigDecimal("3"), new BigDecimal("8.00")));
    }

    @Test
    void perUnitRejectsZeroRate() {
        PerUnitStrategy strategy = new PerUnitStrategy(TransactionType.CREDIT);

        assertThrows(ValidationException.class,
                () -> strategy.amount(new BigDecimal("3"), BigDecimal.ZERO));
    }

    @Test
    void hourlyCalculatesAndRoundsOnlyWhenCallerChooses() throws ValidationException {
        HourlyStrategy strategy = new HourlyStrategy(TransactionType.CREDIT);

        assertAmount("9", strategy.amount(new BigDecimal("45"), new BigDecimal("12.00")));
        assertAmount("4.166666666666667",
                strategy.amount(new BigDecimal("50"), new BigDecimal("5.00")));
    }

    @Test
    void hourlyRejectsNullRate() {
        HourlyStrategy strategy = new HourlyStrategy(TransactionType.CREDIT);

        assertThrows(ValidationException.class,
                () -> strategy.amount(new BigDecimal("45"), null));
    }

    @Test
    void fixedHourlyCalculatesWithItsConfiguredRate() throws ValidationException {
        FixedHourlyStrategy strategy =
                new FixedHourlyStrategy(TransactionType.CREDIT, new BigDecimal("15"));

        assertAmount("30", strategy.amount(new BigDecimal("120"), null));
    }

    @Test
    void fixedHourlyRejectsCallerSuppliedRate() {
        FixedHourlyStrategy strategy =
                new FixedHourlyStrategy(TransactionType.CREDIT, new BigDecimal("15"));

        assertThrows(ValidationException.class,
                () -> strategy.amount(new BigDecimal("120"), new BigDecimal("15")));
    }

    @Test
    void fixedHourlyRejectsZeroConfiguredRate() {
        assertThrows(IllegalArgumentException.class,
                () -> new FixedHourlyStrategy(TransactionType.CREDIT, BigDecimal.ZERO));
    }

    @Test
    void eachStrategyReturnsTheTransactionTypePassedToItsConstructor() {
        assertEquals(TransactionType.DEBIT, new PerUnitStrategy(TransactionType.DEBIT).type());
        assertEquals(TransactionType.DEBIT, new HourlyStrategy(TransactionType.DEBIT).type());
        assertEquals(TransactionType.CREDIT,
                new FixedHourlyStrategy(TransactionType.CREDIT, new BigDecimal("15")).type());
    }

    private static void assertAmount(String expected, BigDecimal actual) {
        BigDecimal expectedAmount = new BigDecimal(expected);
        assertEquals(0, expectedAmount.compareTo(actual),
                () -> "Expected " + expectedAmount + " but was " + actual);
    }
}
