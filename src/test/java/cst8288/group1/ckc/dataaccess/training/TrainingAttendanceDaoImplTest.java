package cst8288.group1.ckc.dataaccess.training;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.dataaccess.DatabaseTest;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.training.TrainingAttendance;
import cst8288.group1.ckc.transferobjects.training.TrainingSession;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Database tests for {@link TrainingAttendanceDaoImpl}.
 *
 * @author Dmytro Dehtiarov
 */
class TrainingAttendanceDaoImplTest extends DatabaseTest {

    private static final int TRAINER_ID = 1;
    private static final int MEMBER_ID = 2;

    private TrainingSessionDao sessionDao;
    private TrainingAttendanceDao attendanceDao;

    @BeforeEach
    void insertTrainerAndMember() throws SQLException {
        Connection connection = DataSource.INSTANCE.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    INSERT INTO users (user_id, name, email, password_hash, role) VALUES
                    (1, 'Training Test Trainer', 'trainer@attendance-test.test', 'x', 'TRAINER'),
                    (2, 'Training Test Member', 'member@attendance-test.test', 'x', 'MEMBER')
                    """);
        }
        sessionDao = new TrainingSessionDaoImpl();
        attendanceDao = new TrainingAttendanceDaoImpl();
    }

    @Test
    void attendanceQualifiesMemberOnlyForTheAttendedSessionCategory() throws DaoException {
        TrainingSession ovenSession = sessionDao.add(ovenSession());
        TrainingAttendance attendance = new TrainingAttendance(ovenSession.trainingId(), MEMBER_ID);

        attendanceDao.add(attendance);

        assertTrue(attendanceDao.hasAttended(MEMBER_ID, EquipmentCategory.OVEN));
        assertFalse(attendanceDao.hasAttended(MEMBER_ID, EquipmentCategory.MIXER));
        assertEquals(List.of(attendance), attendanceDao.findByTraining(ovenSession.trainingId()));
    }

    @Test
    void addingSameAttendanceTwiceThrowsDaoException() throws DaoException {
        TrainingSession session = sessionDao.add(ovenSession());
        TrainingAttendance attendance = new TrainingAttendance(session.trainingId(), MEMBER_ID);
        attendanceDao.add(attendance);

        assertThrows(DaoException.class, () -> attendanceDao.add(attendance));
    }

    private static TrainingSession ovenSession() {
        return new TrainingSession(TRAINER_ID, "Oven safety", EquipmentCategory.OVEN,
                LocalDateTime.of(2027, 1, 15, 10, 0), 60);
    }
}
