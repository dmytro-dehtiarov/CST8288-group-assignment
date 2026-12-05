package cst8288.group1.ckc.dataaccess.training;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.dataaccess.DatabaseTest;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.training.TrainingSession;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Database tests for the {@link TrainingSessionDaoImpl}.
 *
 * @author Dmytro Dehtiarov
 */
class TrainingSessionDaoImplTest extends DatabaseTest {

    private static final int TRAINER_ID = 1;
    private static final int OTHER_TRAINER_ID = 2;

    private TrainingSessionDao sessionDao;

    @BeforeEach
    void insertTrainers() throws SQLException {
        Connection connection = DataSource.INSTANCE.getConnection();
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    INSERT INTO users (user_id, name, email, password_hash, role) VALUES
                    (1, 'Training Test Trainer', 'trainer@training-test.test', 'x', 'TRAINER'),
                    (2, 'Other Training Test Trainer', 'other-trainer@training-test.test', 'x', 'TRAINER')
                    """);
        }
        sessionDao = new TrainingSessionDaoImpl();
    }

    @Test
    void addAndFindByIdReturnSavedSessionWithGeneratedId() throws DaoException {
        TrainingSession session = session("Oven safety", EquipmentCategory.OVEN,
                LocalDateTime.of(2027, 1, 15, 10, 0), 60);

        TrainingSession added = sessionDao.add(session);

        assertTrue(added.trainingId() > 0);
        assertEquals(added, sessionDao.findById(added.trainingId()));
    }

    @Test
    void findByIdReturnsNullWhenSessionDoesNotExist() throws DaoException {
        assertNull(sessionDao.findById(999));
    }

    @Test
    void findByTrainerReturnsOnlyThatTrainersSessionsInTimeOrder() throws DaoException {
        TrainingSession later = sessionDao.add(session(TRAINER_ID, "Later session",
                EquipmentCategory.MIXER, LocalDateTime.of(2027, 1, 16, 10, 0), 45));
        sessionDao.add(session(OTHER_TRAINER_ID, "Other trainer session",
                EquipmentCategory.COOLER, LocalDateTime.of(2027, 1, 14, 10, 0), 30));
        TrainingSession earlier = sessionDao.add(session(TRAINER_ID, "Earlier session",
                EquipmentCategory.OVEN, LocalDateTime.of(2027, 1, 15, 10, 0), 60));

        assertEquals(List.of(earlier, later), sessionDao.findByTrainer(TRAINER_ID));
    }

    @Test
    void findUpcomingExcludesPastSessionsAndIncludesFutureSessions() throws DaoException {
        LocalDateTime now = LocalDateTime.now().withNano(0);
        TrainingSession past = sessionDao.add(session("Past safety",
                EquipmentCategory.OVEN, now.minusDays(1), 60));
        TrainingSession future = sessionDao.add(session("Future safety",
                EquipmentCategory.MIXER, now.plusDays(1), 45));

        List<TrainingSession> upcoming = sessionDao.findUpcoming(now);

        assertFalse(upcoming.contains(past));
        assertTrue(upcoming.contains(future));
    }

    private static TrainingSession session(String title, EquipmentCategory category,
                                           LocalDateTime scheduledAt, int durationMinutes) {
        return new TrainingSession(TRAINER_ID, title, category, scheduledAt, durationMinutes);
    }

    private static TrainingSession session(int trainerId, String title, EquipmentCategory category,
                                           LocalDateTime scheduledAt, int durationMinutes) {
        return new TrainingSession(trainerId, title, category, scheduledAt, durationMinutes);
    }
}
