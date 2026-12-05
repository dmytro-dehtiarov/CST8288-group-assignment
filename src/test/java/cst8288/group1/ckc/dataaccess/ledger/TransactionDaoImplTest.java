package cst8288.group1.ckc.dataaccess.ledger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.dataaccess.DatabaseTest;
import cst8288.group1.ckc.transferobjects.enums.TransactionSource;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;
import cst8288.group1.ckc.transferobjects.ledger.Transaction;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Database tests for {@link TransactionDaoImpl}.
 *
 * @author Dmytro Dehtiarov
 */
class TransactionDaoImplTest extends DatabaseTest {

    private static final int USER_ID = 1;
    private static final int OTHER_USER_ID = 2;
    private TransactionDao dao;

    @BeforeEach
    void insertUsers() throws SQLException {
        Connection connection = DataSource.INSTANCE.getConnection();
        String sql = "INSERT INTO users (user_id, name, email, password_hash) "
                + "VALUES (?, 'Alice', 'alice@transaction-test.test', 'x'), "
                + "(?, 'Bob', 'bob@transaction-test.test', 'x')";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, USER_ID);
            statement.setInt(2, OTHER_USER_ID);
            statement.executeUpdate();
        }
        dao = new TransactionDaoImpl();
    }

    @Test
    void addReturnsGeneratedIdAndFindByIdReadsTheSavedTransaction() throws DaoException {
        Transaction transaction = transaction(USER_ID,
                LocalDateTime.of(2026, 11, 12, 10, 30, 0), "Donation");

        Transaction added = dao.add(transaction);
        Transaction found = dao.findById(added.transactionId());

        assertTrue(added.transactionId() > 0);
        assertEquals(added, found);
    }

    @Test
    void findByIdReturnsNullWhenTransactionDoesNotExist() throws DaoException {
        assertNull(dao.findById(999));
    }

    @Test
    void findByUserReturnsOnlyUsersTransactionsInTimeOrder() throws DaoException {
        Transaction later = dao.add(transaction(USER_ID,
                LocalDateTime.of(2026, 11, 2, 9, 0), "Later"));
        dao.add(transaction(OTHER_USER_ID,
                LocalDateTime.of(2026, 11, 1, 9, 0), "Other user"));
        Transaction earlier = dao.add(transaction(USER_ID,
                LocalDateTime.of(2026, 11, 1, 9, 0), "Earlier"));

        List<Transaction> found = dao.findByUser(USER_ID);
        assertEquals(List.of(earlier, later), found);
        assertEquals(List.of(earlier, later), found);
    }

    @Test
    void findByUserAndMonthReturnsOnlyTransactionWithinMonthBoundaries() throws DaoException {
        dao.add(transaction(USER_ID,
                LocalDateTime.of(2026, 11, 30, 23, 59, 59), "Before December"));
        Transaction december = dao.add(transaction(USER_ID,
                LocalDateTime.of(2026, 12, 1, 0, 0), "December"));
        dao.add(transaction(USER_ID,
                LocalDateTime.of(2027, 1, 1, 0, 0), "After December"));

        List<Transaction> found = dao.findByUserAndMonth(USER_ID, YearMonth.of(2026, 12));

        assertEquals(List.of(december), found);
    }

    private static Transaction transaction(int userId, LocalDateTime createdAt, String description) {
        return new Transaction(0, userId, TransactionType.CREDIT, TransactionSource.DONATION,
                new BigDecimal("12.50"), description, createdAt);
    }
}
