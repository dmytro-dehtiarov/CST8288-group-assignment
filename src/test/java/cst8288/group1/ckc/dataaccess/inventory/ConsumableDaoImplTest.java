package cst8288.group1.ckc.dataaccess.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DatabaseTest;
import cst8288.group1.ckc.transferobjects.enums.ConsumableUnit;
import cst8288.group1.ckc.transferobjects.inventory.Consumable;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Database tests for {@link ConsumableDaoImpl}.
 *
 * @author Sam Corbett
 */
class ConsumableDaoImplTest extends DatabaseTest {

    private ConsumableDao dao;

    @BeforeEach
    void setUp() {
        dao = new ConsumableDaoImpl();
    }

    @Test
    void addReturnsGeneratedIdAndFindByIdReadsSavedConsumable() throws DaoException {
        Consumable added = dao.add(new Consumable(
                "All-purpose flour",
                ConsumableUnit.KG,
                new BigDecimal("1.50"),
                new BigDecimal("20.00")));

        assertNotNull(added.getConsumableId());
        assertTrue(added.getConsumableId() > 0);

        Consumable found = dao.findById(added.getConsumableId());
        assertNotNull(found);
        assertEquals(added.getConsumableId(), found.getConsumableId());
        assertEquals("All-purpose flour", found.getName());
        assertEquals(ConsumableUnit.KG, found.getUnit());
        assertEquals(new BigDecimal("1.50"), found.getCreditValuePerUnit());
        assertEquals(new BigDecimal("20.00"), found.getReorderLevel());
    }

    @Test
    void findByIdReturnsNullWhenConsumableDoesNotExist() throws DaoException {
        assertNull(dao.findById(999));
    }

    @Test
    void findAllReturnsAllConsumablesOrderedByName() throws DaoException {
        dao.add(new Consumable("White sugar", ConsumableUnit.KG,
                new BigDecimal("2.00"), new BigDecimal("10.00")));
        dao.add(new Consumable("Eggs", ConsumableUnit.UNIT,
                new BigDecimal("0.30"), new BigDecimal("60.00")));
        dao.add(new Consumable("Milk", ConsumableUnit.L,
                new BigDecimal("1.25"), new BigDecimal("5.00")));

        List<Consumable> all = dao.findAll();

        assertEquals(3, all.size());
        assertEquals("Eggs", all.get(0).getName());
        assertEquals(ConsumableUnit.UNIT, all.get(0).getUnit());
        assertEquals("Milk", all.get(1).getName());
        assertEquals(ConsumableUnit.L, all.get(1).getUnit());
        assertEquals("White sugar", all.get(2).getName());
        assertEquals(ConsumableUnit.KG, all.get(2).getUnit());
    }
}
