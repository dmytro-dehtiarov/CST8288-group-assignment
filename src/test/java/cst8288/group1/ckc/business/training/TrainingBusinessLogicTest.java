package cst8288.group1.ckc.business.training;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.ledger.LedgerBusinessLogic;
import cst8288.group1.ckc.dataaccess.ledger.TransactionDao;
import cst8288.group1.ckc.dataaccess.training.TrainingAttendanceDao;
import cst8288.group1.ckc.dataaccess.training.TrainingSessionDao;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.enums.TransactionSource;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;
import cst8288.group1.ckc.transferobjects.ledger.Transaction;
import cst8288.group1.ckc.transferobjects.training.TrainingAttendance;
import cst8288.group1.ckc.transferobjects.training.TrainingSession;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.Test;

/**
 * Tests training attendance rules and trainer credits without a database.
 *
 * @author Dmytro Dehtiarov
 */
class TrainingBusinessLogicTest {

    private static final int TRAINER_ID = 10;
    private static final int MEMBER_ID = 20;
    private static final int TRAINING_ID = 30;

    @Test
    void scheduleRejectsTitleContainingOnlyWhitespace() {
        Fixture fixture = new Fixture(null);

        assertThrows(ValidationException.class,
                () -> fixture.logic.schedule(TRAINER_ID, "   ", EquipmentCategory.OVEN,
                        LocalDateTime.now().plusDays(1), 60));
        assertNull(fixture.sessionDao.addedSession);
    }

    @Test
    void scheduleAcceptsTitleOfExactly100Characters() throws Exception {
        Fixture fixture = new Fixture(null);
        String title = "x".repeat(100);

        TrainingSession scheduled = fixture.logic.schedule(TRAINER_ID, title, EquipmentCategory.OVEN,
                LocalDateTime.now().plusDays(1), 60);

        assertEquals(title, scheduled.title());
        assertEquals(title, fixture.sessionDao.addedSession.title());
    }

    @Test
    void scheduleRejectsTitleLongerThan100Characters() {
        Fixture fixture = new Fixture(null);

        assertThrows(ValidationException.class,
                () -> fixture.logic.schedule(TRAINER_ID, "x".repeat(101), EquipmentCategory.OVEN,
                        LocalDateTime.now().plusDays(1), 60));
        assertNull(fixture.sessionDao.addedSession);
    }

    @Test
    void scheduleRejectsPastDate() {
        Fixture fixture = new Fixture(null);

        assertThrows(ValidationException.class,
                () -> fixture.logic.schedule(TRAINER_ID, "Oven safety", EquipmentCategory.OVEN,
                        LocalDateTime.now().minusMinutes(1), 60));
        assertNull(fixture.sessionDao.addedSession);
    }

    @Test
    void scheduleTrimsTitleBeforeSaving() throws Exception {
        Fixture fixture = new Fixture(null);

        TrainingSession scheduled = fixture.logic.schedule(TRAINER_ID, "  Oven safety  ",
                EquipmentCategory.OVEN, LocalDateTime.now().plusDays(1), 60);

        assertEquals("Oven safety", scheduled.title());
        assertEquals("Oven safety", fixture.sessionDao.addedSession.title());
    }

    @Test
    void scheduleChecksMaximumLengthAfterTrimming() throws Exception {
        Fixture fixture = new Fixture(null);
        String title = "x".repeat(98);

        TrainingSession scheduled = fixture.logic.schedule(TRAINER_ID, title + "     ",
                EquipmentCategory.OVEN, LocalDateTime.now().plusDays(1), 60);

        assertEquals(title, scheduled.title());
        assertEquals(title, fixture.sessionDao.addedSession.title());
    }

    @Test
    void recordAttendanceRejectsMissingSession() {
        Fixture fixture = new Fixture(null);

        assertThrows(ValidationException.class,
                () -> fixture.logic.recordAttendance(TRAINER_ID, TRAINING_ID, MEMBER_ID));
        assertTrue(fixture.attendanceDao.attendances.isEmpty());
        assertTrue(fixture.transactionDao.transactions.isEmpty());
    }

    @Test
    void recordAttendanceRejectsSomeoneOtherThanTheSessionTrainer() {
        Fixture fixture = new Fixture(session(LocalDateTime.now().minusMinutes(1)));

        assertThrows(ValidationException.class,
                () -> fixture.logic.recordAttendance(TRAINER_ID + 1, TRAINING_ID, MEMBER_ID));
        assertTrue(fixture.attendanceDao.attendances.isEmpty());
        assertTrue(fixture.transactionDao.transactions.isEmpty());
    }

    @Test
    void recordAttendanceRejectsSessionThatHasNotStarted() {
        Fixture fixture = new Fixture(session(LocalDateTime.now().plusHours(1)));

        assertThrows(ValidationException.class,
                () -> fixture.logic.recordAttendance(TRAINER_ID, TRAINING_ID, MEMBER_ID));
        assertTrue(fixture.attendanceDao.attendances.isEmpty());
        assertTrue(fixture.transactionDao.transactions.isEmpty());
    }

    @Test
    void recordAttendanceRejectsDuplicateMember() {
        Fixture fixture = new Fixture(session(LocalDateTime.now().minusMinutes(1)));
        fixture.attendanceDao.attendances.add(new TrainingAttendance(TRAINING_ID, MEMBER_ID));

        assertThrows(ValidationException.class,
                () -> fixture.logic.recordAttendance(TRAINER_ID, TRAINING_ID, MEMBER_ID));
        assertEquals(1, fixture.attendanceDao.attendances.size());
        assertTrue(fixture.transactionDao.transactions.isEmpty());
    }

    @Test
    void creditsTrainerOnlyWhenFirstAttendanceIsRecorded() throws Exception {
        Fixture fixture = new Fixture(session(LocalDateTime.now().minusMinutes(1)));

        fixture.logic.recordAttendance(TRAINER_ID, TRAINING_ID, MEMBER_ID);
        fixture.logic.recordAttendance(TRAINER_ID, TRAINING_ID, MEMBER_ID + 1);

        assertEquals(List.of(new TrainingAttendance(TRAINING_ID, MEMBER_ID),
                new TrainingAttendance(TRAINING_ID, MEMBER_ID + 1)), fixture.attendanceDao.attendances);
        assertEquals(1, fixture.transactionDao.transactions.size());
        Transaction credit = fixture.transactionDao.transactions.getFirst();
        assertEquals(TRAINER_ID, credit.userId());
        assertEquals(TransactionType.CREDIT, credit.type());
        assertEquals(TransactionSource.TRAINING, credit.source());
        assertEquals(0, new BigDecimal("20.00").compareTo(credit.amount()));
    }

    private static TrainingSession session(LocalDateTime scheduledAt) {
        return new TrainingSession(TRAINING_ID, TRAINER_ID, "Oven safety", EquipmentCategory.OVEN,
                scheduledAt, 60);
    }

    private static class Fixture {
        private final FakeSessionDao sessionDao;
        private final FakeAttendanceDao attendanceDao = new FakeAttendanceDao();
        private final FakeTransactionDao transactionDao = new FakeTransactionDao();
        private final TrainingBusinessLogic logic;

        private Fixture(TrainingSession session) {
            sessionDao = new FakeSessionDao(session);
            logic = new TrainingBusinessLogic(sessionDao, attendanceDao,
                    new LedgerBusinessLogic(transactionDao));
        }
    }

    private static class FakeSessionDao implements TrainingSessionDao {
        private final TrainingSession session;
        private TrainingSession addedSession;

        private FakeSessionDao(TrainingSession session) {
            this.session = session;
        }

        @Override
        public TrainingSession add(TrainingSession newSession) {
            addedSession = newSession;
            return newSession;
        }

        @Override
        public TrainingSession findById(int trainingId) {
            return session != null && session.trainingId() == trainingId ? session : null;
        }

        @Override
        public List<TrainingSession> findByTrainer(int trainerId) {
            return session != null && session.trainerId() == trainerId ? List.of(session) : List.of();
        }

        @Override
        public List<TrainingSession> findUpcoming(LocalDateTime from) {
            return session != null && !session.scheduledAt().isBefore(from) ? List.of(session) : List.of();
        }
    }

    private static class FakeAttendanceDao implements TrainingAttendanceDao {
        private final List<TrainingAttendance> attendances = new ArrayList<>();

        @Override
        public void add(TrainingAttendance attendance) {
            attendances.add(attendance);
        }

        @Override
        public List<TrainingAttendance> findByTraining(int trainingId) {
            return attendances.stream()
                    .filter(attendance -> attendance.trainingId() == trainingId)
                    .toList();
        }

        @Override
        public boolean hasAttended(int userId, EquipmentCategory category) {
            return false;
        }
    }

    private static class FakeTransactionDao implements TransactionDao {
        private final List<Transaction> transactions = new ArrayList<>();

        @Override
        public Transaction add(Transaction transaction) {
            transactions.add(transaction);
            return transaction;
        }

        @Override
        public Transaction findById(int transactionId) {
            return transactions.stream()
                    .filter(transaction -> transaction.transactionId() == transactionId)
                    .findFirst()
                    .orElse(null);
        }

        @Override
        public List<Transaction> findByUser(int userId) {
            return transactions.stream()
                    .filter(transaction -> transaction.userId() == userId)
                    .toList();
        }

        @Override
        public List<Transaction> findByUserAndMonth(int userId, YearMonth month) {
            return findByUser(userId).stream()
                    .filter(transaction -> YearMonth.from(transaction.createdAt()).equals(month))
                    .toList();
        }
    }
}
