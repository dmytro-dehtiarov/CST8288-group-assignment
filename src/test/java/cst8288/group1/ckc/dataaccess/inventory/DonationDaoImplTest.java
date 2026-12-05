package cst8288.group1.ckc.dataaccess.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.dataaccess.DatabaseTest;
import cst8288.group1.ckc.transferobjects.enums.ConsumableUnit;
import cst8288.group1.ckc.transferobjects.inventory.Consumable;
import cst8288.group1.ckc.transferobjects.inventory.Donation;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Database tests for {@link DonationDaoImpl}.
 *
 * @author Sam Corbett
 */
class DonationDaoImplTest extends DatabaseTest {

    private static final int USER_ID = 1;

    private DonationDao dao;
    private int flourId;
    private int sugarId;

    @BeforeEach
    void setUp() throws SQLException, DaoException {
        Connection conn = DataSource.INSTANCE.getConnection();
        String sql = "INSERT INTO users (user_id, name, email, password_hash) "
                + "VALUES (?, 'Alice', 'alice@donation-test.test', 'x')";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, USER_ID);
            ps.executeUpdate();
        }
        ConsumableDao consumableDao = new ConsumableDaoImpl();
        flourId = consumableDao.add(new Consumable("Flour", ConsumableUnit.KG,
                new BigDecimal("1.50"), new BigDecimal("10.00"))).getConsumableId();
        sugarId = consumableDao.add(new Consumable("Sugar", ConsumableUnit.KG,
                new BigDecimal("2.00"), new BigDecimal("5.00"))).getConsumableId();
        dao = new DonationDaoImpl();
    }

    @Test
    void addPersistsDonationAndFindByConsumableReturnsIt() throws DaoException {
        LocalDateTime time = LocalDateTime.of(2026, 11, 1, 9, 0);
        Donation saved = dao.add(new Donation(flourId, USER_ID, new BigDecimal("12.50"), time));

        assertNotNull(saved.getDonationId());
        assertTrue(saved.getDonationId() > 0);

        List<Donation> found = dao.findByConsumable(flourId);
        assertEquals(1, found.size());
        assertEquals(saved.getDonationId(), found.get(0).getDonationId());
        assertEquals(new BigDecimal("12.50"), found.get(0).getQuantity());
        assertEquals(time, found.get(0).getDonatedAt());
    }

    @Test
    void findByConsumableExcludesOtherConsumables() throws DaoException {
        dao.add(new Donation(flourId, USER_ID, new BigDecimal("5.00"),
                LocalDateTime.of(2026, 11, 1, 9, 0)));
        dao.add(new Donation(sugarId, USER_ID, new BigDecimal("3.00"),
                LocalDateTime.of(2026, 11, 1, 9, 30)));

        List<Donation> found = dao.findByConsumable(flourId);
        assertEquals(1, found.size());
        assertEquals(flourId, found.get(0).getConsumableId());
    }

    @Test
    void getTotalDonatedSumsQuantitiesAndReturnsZeroWhenEmpty() throws DaoException {
        assertEquals(0, BigDecimal.ZERO.compareTo(dao.getTotalDonated(flourId)));

        dao.add(new Donation(flourId, USER_ID, new BigDecimal("10.25"),
                LocalDateTime.of(2026, 11, 1, 9, 0)));
        dao.add(new Donation(flourId, USER_ID, new BigDecimal("4.75"),
                LocalDateTime.of(2026, 11, 2, 9, 0)));
        dao.add(new Donation(sugarId, USER_ID, new BigDecimal("99.00"),
                LocalDateTime.of(2026, 11, 2, 9, 0)));

        assertEquals(new BigDecimal("15.00"), dao.getTotalDonated(flourId));
    }
}
