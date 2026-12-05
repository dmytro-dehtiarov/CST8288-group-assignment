package cst8288.group1.ckc.dataaccess.training;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.training.TrainingAttendance;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link TrainingAttendanceDao}.
 *
 * @author Dmytro Dehtiarov
 */
public class TrainingAttendanceDaoImpl implements TrainingAttendanceDao {

    /**
     * {@inheritDoc}
     */
    @Override
    public void add(TrainingAttendance attendance) throws DaoException {
        String sql = """
                INSERT INTO training_attendance (training_id, user_id)
                VALUES (?, ?)
                """;

        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setInt(1, attendance.trainingId());
                statement.setInt(2, attendance.userId());
                statement.executeUpdate();
            }
        } catch (SQLException e) {
            throw new DaoException("Insert failed", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<TrainingAttendance> findByTraining(int trainingId) throws DaoException {
        List<TrainingAttendance> attendances = new ArrayList<>();
        String sql = """
                SELECT training_id, user_id
                FROM training_attendance
                WHERE training_id = ?
                ORDER BY user_id
                """;

        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setInt(1, trainingId);
                try (ResultSet resultSet = statement.executeQuery()) {
                    while (resultSet.next()) {
                        attendances.add(new TrainingAttendance(
                                resultSet.getInt("training_id"),
                                resultSet.getInt("user_id")));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Find by training failed", e);
        }
        return attendances;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public boolean hasAttended(int userId, EquipmentCategory category) throws DaoException {
        String sql = """
                SELECT 1
                FROM training_attendance attendance
                JOIN training_sessions training ON training.training_id = attendance.training_id
                WHERE attendance.user_id = ?
                AND training.equipment_category = ?
                LIMIT 1
                """;

        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement statement = conn.prepareStatement(sql)) {
                statement.setInt(1, userId);
                statement.setString(2, category.name());
                try (ResultSet resultSet = statement.executeQuery()) {
                    return resultSet.next();
                }
            }
        } catch (SQLException e) {
            throw new DaoException("Check attendance failed", e);
        }
    }
}
