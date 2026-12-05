package cst8288.group1.ckc.business.training;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.ledger.LedgerBusinessLogic;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.training.TrainingAttendanceDao;
import cst8288.group1.ckc.dataaccess.training.TrainingSessionDao;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.enums.TransactionSource;
import cst8288.group1.ckc.transferobjects.training.TrainingAttendance;
import cst8288.group1.ckc.transferobjects.training.TrainingSession;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Training sessions, attendance and the qualifications they give members.
 *
 * @author Dmytro Dehtiarov
 */
public class TrainingBusinessLogic {

    private final TrainingSessionDao sessionDao;
    private final TrainingAttendanceDao attendanceDao;
    private final LedgerBusinessLogic ledger;

    /**
     * Creates the training logic.
     *
     * @param sessionDao    storage for training sessions
     * @param attendanceDao storage for attendance
     * @param ledger        the ledger that credits trainers
     */
    public TrainingBusinessLogic(TrainingSessionDao sessionDao, TrainingAttendanceDao attendanceDao,
                                 LedgerBusinessLogic ledger) {
        this.sessionDao = Objects.requireNonNull(sessionDao, "sessionDao");
        this.attendanceDao = Objects.requireNonNull(attendanceDao, "attendanceDao");
        this.ledger = Objects.requireNonNull(ledger, "ledger");
    }

    /**
     * Tells whether a member may use equipment of a category: true when the member attended a
     * training session for that category.
     *
     * @param userId   the member
     * @param category the equipment category
     * @return {@code true} if the member is qualified
     * @throws DaoException if reading attendance fails
     */
    public boolean isQualified(int userId, EquipmentCategory category) throws DaoException {
        return attendanceDao.hasAttended(userId, category);
    }

    /**
     * Schedules a training session.
     *
     * @param trainerId         the trainer who runs the session
     * @param title             the session title
     * @param equipmentCategory the equipment category the session qualifies members for
     * @param scheduledAt       the start date and time, must be in the future
     * @param durationMinutes   the length in minutes, must be more than 0
     * @return the saved session with its generated id
     * @throws ValidationException if the title, start time, or duration is invalid
     * @throws DaoException        if the session cannot be saved
     */
    public TrainingSession schedule(int trainerId, String title,
                                    EquipmentCategory equipmentCategory,
                                    LocalDateTime scheduledAt,
                                    int durationMinutes) throws ValidationException, DaoException {
        if (title == null) {
            throw new ValidationException("Title cannot be null");
        }
        String trimmedTitle = title.trim();
        if (trimmedTitle.isEmpty()) {
            throw new ValidationException("Title cannot be empty");
        }
        if (trimmedTitle.length() > 100) {
            throw new ValidationException("Title is too long");
        }
        if (scheduledAt.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Training must be scheduled in the future");
        }
        if (durationMinutes <= 0) {
            throw new ValidationException("Duration must be more than 0 minutes");
        }
        return sessionDao.add(new TrainingSession(
                trainerId,
                trimmedTitle,
                equipmentCategory,
                scheduledAt,
                durationMinutes)
        );
    }

    /**
     * Records a member's attendance and credits the trainer once, when the first attendance is
     * recorded for the session.
     *
     * @param trainerId  the user recording attendance; must own the session
     * @param trainingId the session
     * @param userId     the member who attended
     * @throws ValidationException if the session is missing, belongs to another trainer, has not
     *                             started, or the member is already marked present
     * @throws DaoException        if reading or writing attendance or recording the trainer's credit fails
     */
    public void recordAttendance(int trainerId, int trainingId, int userId)
            throws ValidationException, DaoException {
        TrainingSession session = sessionDao.findById(trainingId);
        if (session == null) {
            throw new ValidationException("Training session does not exist");
        }
        if (session.trainerId() != trainerId) {
            throw new ValidationException("Only the session trainer can record attendance");
        }
        if (session.scheduledAt().isAfter(LocalDateTime.now())) {
            throw new ValidationException("Training has not started yet");
        }

        List<TrainingAttendance> attendances = attendanceDao.findByTraining(trainingId);
        if (attendances.stream().anyMatch(attendance -> attendance.userId() == userId)) {
            throw new ValidationException("Member is already marked as attending");
        }

        boolean firstAttendance = attendances.isEmpty();
        attendanceDao.add(new TrainingAttendance(trainingId, userId));
        if (firstAttendance) {
            ledger.record(trainerId, TransactionSource.TRAINING,
                    BigDecimal.valueOf(session.durationMinutes()), null,
                    "Training " + trainingId + ": " + session.title());
        }
    }

    /**
     * Returns a trainer's sessions, oldest first.
     *
     * @param trainerId the trainer
     * @return the sessions; empty when there are none
     * @throws DaoException if reading fails
     */
    public List<TrainingSession> getSessionsForTrainer(int trainerId) throws DaoException {
        return sessionDao.findByTrainer(trainerId);
    }

    /**
     * Returns who attended a session.
     *
     * @param trainingId the session
     * @return the attendance records; empty when nobody is recorded yet
     * @throws DaoException if reading fails
     */
    public List<TrainingAttendance> getAttendance(int trainingId) throws DaoException {
        return attendanceDao.findByTraining(trainingId);
    }
}