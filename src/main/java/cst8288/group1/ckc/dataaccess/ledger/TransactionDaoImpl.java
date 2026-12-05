package cst8288.group1.ckc.dataaccess.ledger;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.transferobjects.enums.TransactionSource;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;
import cst8288.group1.ckc.transferobjects.ledger.Transaction;

import java.sql.*;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link TransactionDao}.
 *
 * @author Dmytro Dehtiarov
 */
public class TransactionDaoImpl implements TransactionDao {

    private static final String COLUMNS = "transaction_id, user_id, type, source, amount, description, created_at";

    /**
     * {@inheritDoc}
     */
    @Override
    public Transaction add(Transaction transaction) throws DaoException {
        String sql = """
                INSERT INTO transactions (
                    user_id,
                    type,
                    source,
                    amount,
                    description,
                    created_at)
                VALUES (?, ?, ?, ?, ?, ?)
                """;
        int transactionId;
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try(PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setInt(1, transaction.userId());
                statement.setString(2, transaction.type().name());
                statement.setString(3, transaction.source().name());
                statement.setBigDecimal(4, transaction.amount());
                statement.setString(5, transaction.description());
                statement.setObject(6, transaction.createdAt());
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new DaoException("Insert failed: no transaction_id was generated");
                    }
                    transactionId = keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Insert failed", e);
        }

        return new Transaction(
                transactionId,
                transaction.userId(),
                transaction.type(),
                transaction.source(),
                transaction.amount(),
                transaction.description(),
                transaction.createdAt());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Transaction findById(int transactionId) throws DaoException {
        String sql = """
                SELECT
                    %s
                FROM transactions
                WHERE transaction_id = ?
                """.formatted(COLUMNS);

        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setInt(1, transactionId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? mapTransaction(resultSet) : null;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Find by id failed", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Transaction> findByUser(int userId) throws DaoException {
        List<Transaction> transactions = new ArrayList<>();

        String sql = """
                SELECT
                    %s
                FROM transactions
                WHERE user_id = ?
                ORDER BY created_at, transaction_id
                """.formatted(COLUMNS);

        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setInt(1, userId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        transactions.add(mapTransaction(resultSet));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Find by user failed", e);
        }
        return transactions;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Transaction> findByUserAndMonth(int userId, YearMonth month) throws DaoException {
        List<Transaction> transactions = new ArrayList<>();

        String sql = """
                SELECT
                    %s
                FROM transactions
                WHERE user_id = ?
                AND created_at >= ?
                AND created_at < ?
                ORDER BY created_at, transaction_id
                """.formatted(COLUMNS);

        LocalDateTime monthStart = month.atDay(1).atStartOfDay();
        LocalDateTime nextMonthStart = month.plusMonths(1).atDay(1).atStartOfDay();

        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setInt(1, userId);
                statement.setObject(2, monthStart);
                statement.setObject(3, nextMonthStart);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        transactions.add(mapTransaction(resultSet));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Find by user and month failed", e);
        }
        return transactions;
    }

    private static Transaction mapTransaction(ResultSet resultSet)
            throws SQLException {
        return new Transaction(
                resultSet.getInt("transaction_id"),
                resultSet.getInt("user_id"),
                TransactionType.valueOf(resultSet.getString("type")),
                TransactionSource.valueOf(resultSet.getString("source")),
                resultSet.getBigDecimal("amount"),
                resultSet.getString("description"),
                resultSet.getObject("created_at", LocalDateTime.class));
    }
}
