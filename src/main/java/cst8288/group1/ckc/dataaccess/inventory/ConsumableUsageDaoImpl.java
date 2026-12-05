package cst8288.group1.ckc.dataaccess.inventory;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.transferobjects.inventory.ConsumableUsage;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link ConsumableUsageDao} for MySQL.
 *
 * @author Sam Corbett
 */
public class ConsumableUsageDaoImpl implements ConsumableUsageDao {

    private static final String COLUMNS =
            "usage_id, consumable_id, user_id, session_id, quantity, used_at";

    /**
     * Default constructor creates the DAO.
     */
    public ConsumableUsageDaoImpl() {}

    /**
     * {@inheritDoc}
     */
    @Override
    public ConsumableUsage add(ConsumableUsage usage) throws DaoException {
        String sql = "INSERT INTO consumable_usages "
                + "(consumable_id, user_id, session_id, quantity, used_at) "
                + "VALUES (?, ?, ?, ?, ?)";
        LocalDateTime usedAt = usage.getUsedAt() != null
                ? usage.getUsedAt()
                : LocalDateTime.now();
        int usageId;
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, usage.getConsumableId());
                ps.setInt(2, usage.getUserId());
                if (usage.getSessionId() != null) {
                    ps.setInt(3, usage.getSessionId());
                } else {
                    ps.setNull(3, Types.INTEGER);
                }
                ps.setBigDecimal(4, usage.getQuantity());
                ps.setObject(5, usedAt);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new DaoException("Insert failed: no usage_id was generated");
                    }
                    usageId = keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("add consumable usage failed", e);
        }
        return new ConsumableUsage(
                usageId,
                usage.getConsumableId(),
                usage.getUserId(),
                usage.getSessionId(),
                usage.getQuantity(),
                usedAt);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<ConsumableUsage> findBySession(int sessionId) throws DaoException {
        String sql = "SELECT " + COLUMNS + " FROM consumable_usages "
                + "WHERE session_id = ? ORDER BY used_at, usage_id";
        List<ConsumableUsage> usages = new ArrayList<>();
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, sessionId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        usages.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("findBySession failed", e);
        }
        return usages;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal getTotalUsed(int consumableId) throws DaoException {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM consumable_usages "
                + "WHERE consumable_id = ?";
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, consumableId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        BigDecimal total = rs.getBigDecimal(1);
                        return total != null ? total : BigDecimal.ZERO;
                    }
                    return BigDecimal.ZERO;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("getTotalUsed failed", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal getUsageSince(int consumableId, LocalDateTime since) throws DaoException {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM consumable_usages "
                + "WHERE consumable_id = ? AND used_at >= ?";
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, consumableId);
                ps.setObject(2, since);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        BigDecimal total = rs.getBigDecimal(1);
                        return total != null ? total : BigDecimal.ZERO;
                    }
                    return BigDecimal.ZERO;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("getUsageSince failed", e);
        }
    }

    private static ConsumableUsage mapRow(ResultSet rs) throws SQLException {
        return new ConsumableUsage(
                rs.getInt("usage_id"),
                rs.getInt("consumable_id"),
                rs.getInt("user_id"),
                rs.getObject("session_id", Integer.class),
                rs.getBigDecimal("quantity"),
                rs.getObject("used_at", LocalDateTime.class));
    }
}
