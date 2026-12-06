package cst8288.group1.ckc.dataaccess.equipment;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.transferobjects.equipment.UsageSessionDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/** JDBC data access for equipment usage sessions. 
 *
 * @author Andrew Caelan Roberge-Toll
 */
public class UsageSessionDAOImpl implements UsageSessionDAO {
    private static final String COLUMNS = "session_id, equipment_id, user_id, check_in_at, check_out_at";

    /** {@inheritDoc} */
    @Override
    public double getUsageHoursSince(int equipmentId, LocalDateTime lastMaintenanceAt) throws DaoException {
        String sql = "SELECT check_in_at, check_out_at FROM usage_sessions "
                + "WHERE equipment_id = ? AND check_out_at IS NOT NULL"
                + (lastMaintenanceAt == null ? "" : " AND check_out_at > ?");
        Duration total = Duration.ZERO;
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, equipmentId);
                if (lastMaintenanceAt != null) {
                    statement.setObject(2, lastMaintenanceAt);
                }
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        LocalDateTime start = rows.getObject("check_in_at", LocalDateTime.class);
                        LocalDateTime end = rows.getObject("check_out_at", LocalDateTime.class);
                        if (lastMaintenanceAt != null && start.isBefore(lastMaintenanceAt)) {
                            start = lastMaintenanceAt;
                        }
                        total = total.plus(Duration.between(start, end));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("getUsageHoursSince failed", e);
        }
        return total.toSeconds() / 3600.0 + total.toNanosPart() / 3_600_000_000_000.0;
    }

    /** {@inheritDoc} */
    @Override
    public int insertSession(UsageSessionDTO session) throws DaoException {
        String sql = "INSERT INTO usage_sessions (equipment_id, user_id, check_in_at, check_out_at) "
                + "VALUES (?, ?, ?, ?)";
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                setFields(statement, session);
                statement.executeUpdate();
                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("insertSession failed", e);
        }
        throw new DaoException("insertSession failed: no session id was generated");
    }

    /** {@inheritDoc} */
    @Override
    public void updateSession(UsageSessionDTO session) throws DaoException {
        String sql = "UPDATE usage_sessions SET equipment_id = ?, user_id = ?, check_in_at = ?, "
                + "check_out_at = ? WHERE session_id = ?";
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                setFields(statement, session);
                statement.setInt(5, session.getSessionId());
                if (statement.executeUpdate() == 0) {
                    throw new DaoException("updateSession failed: no session with id " + session.getSessionId());
                }
            }
        } catch (SQLException e) {
            throw new DaoException("updateSession failed", e);
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<UsageSessionDTO> findAllActiveSessions() throws DaoException {
        String sql = "SELECT " + COLUMNS + " FROM usage_sessions WHERE check_out_at IS NULL ORDER BY session_id";
        List<UsageSessionDTO> sessions = new ArrayList<>();
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql);
                 ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    sessions.add(mapRow(rows));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("findAllActiveSessions failed", e);
        }
        return sessions;
    }

    /** {@inheritDoc} */
    @Override
    public List<UsageSessionDTO> findActiveSessionByUserId(int userId) throws DaoException {
        String sql = "SELECT " + COLUMNS + " FROM usage_sessions WHERE user_id = ? "
                + "AND check_out_at IS NULL ORDER BY session_id";
        List<UsageSessionDTO> sessions = new ArrayList<>();
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, userId);
                try (ResultSet rows = statement.executeQuery()) {
                    while (rows.next()) {
                        sessions.add(mapRow(rows));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("findActiveSessionByUserId failed", e);
        }
        return sessions;
    }

    /** {@inheritDoc} */
    @Override
    public UsageSessionDTO findActiveSessionByEquipment(int equipmentId) throws DaoException {
        return findActive("equipment_id", equipmentId);
    }

    private UsageSessionDTO findActive(String column, int id) throws DaoException {
        String sql = "SELECT " + COLUMNS + " FROM usage_sessions WHERE " + column
                + " = ? AND check_out_at IS NULL ORDER BY session_id LIMIT 1";
        try {
            Connection connection = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setInt(1, id);
                try (ResultSet rows = statement.executeQuery()) {
                    return rows.next() ? mapRow(rows) : null;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("findActiveSession failed", e);
        }
    }

    private void setFields(PreparedStatement statement, UsageSessionDTO session) throws SQLException {
        statement.setInt(1, session.getEquipmentId());
        statement.setInt(2, session.getUserId());
        statement.setObject(3, session.getCheckInAt());
        statement.setObject(4, session.getCheckOutAt());
    }

    private UsageSessionDTO mapRow(ResultSet row) throws SQLException {
        UsageSessionDTO session = new UsageSessionDTO();
        session.setSessionId(row.getInt("session_id"));
        session.setEquipmentId(row.getInt("equipment_id"));
        session.setUserId(row.getInt("user_id"));
        session.setCheckInAt(row.getObject("check_in_at", LocalDateTime.class));
        session.setCheckOutAt(row.getObject("check_out_at", LocalDateTime.class));
        return session;
    }
}
