package cst8288.group1.ckc.dataaccess.training;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.training.TrainingSession;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link TrainingSessionDao}.
 *
 * @author Dmytro Dehtiarov
 */
public class TrainingSessionDaoImpl implements TrainingSessionDao {

    private static final String COLUMNS =
            "training_id, trainer_id, title, equipment_category, scheduled_at, duration_minutes";

    /**
     * {@inheritDoc}
     */
    @Override
    public TrainingSession add(TrainingSession session) throws DaoException {
        String sql = """
                INSERT INTO training_sessions (
                    trainer_id,
                    title,
                    equipment_category,
                    scheduled_at,
                    duration_minutes)
                VALUES (?, ?, ?, ?, ?)
                """;
        int trainingId;

        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                statement.setInt(1, session.trainerId());
                statement.setString(2, session.title());
                statement.setString(3, session.equipmentCategory().name());
                statement.setObject(4, session.scheduledAt());
                statement.setInt(5, session.durationMinutes());
                statement.executeUpdate();

                try (ResultSet keys = statement.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new DaoException("Insert training session failed: no training_id was generated");
                    }
                    trainingId = keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Insert training session failed", e);
        }

        return new TrainingSession(
                trainingId,
                session.trainerId(),
                session.title(),
                session.equipmentCategory(),
                session.scheduledAt(),
                session.durationMinutes());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public TrainingSession findById(int trainingId) throws DaoException {
        String sql = """
                SELECT %s
                FROM training_sessions
                WHERE training_id = ?
                """.formatted(COLUMNS);

        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setInt(1, trainingId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next() ? mapSession(resultSet) : null;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Find training session by id failed", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<TrainingSession> findByTrainer(int trainerId) throws DaoException {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = """
                SELECT %s
                FROM training_sessions
                WHERE trainer_id = ?
                ORDER BY scheduled_at, training_id
                """.formatted(COLUMNS);

        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setInt(1, trainerId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        sessions.add(mapSession(resultSet));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Find training sessions by trainer failed", e);
        }
        return sessions;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<TrainingSession> findUpcoming(LocalDateTime from) throws DaoException {
        List<TrainingSession> sessions = new ArrayList<>();
        String sql = """
                SELECT %s
                FROM training_sessions
                WHERE scheduled_at >= ?
                ORDER BY scheduled_at, training_id
                """.formatted(COLUMNS);

        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setObject(1, from);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        sessions.add(mapSession(resultSet));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Find upcoming training sessions failed", e);
        }
        return sessions;
    }

    private static TrainingSession mapSession(ResultSet resultSet) throws SQLException {
        return new TrainingSession(
                resultSet.getInt("training_id"),
                resultSet.getInt("trainer_id"),
                resultSet.getString("title"),
                EquipmentCategory.valueOf(resultSet.getString("equipment_category")),
                resultSet.getObject("scheduled_at", LocalDateTime.class),
                resultSet.getInt("duration_minutes"));
    }
}
