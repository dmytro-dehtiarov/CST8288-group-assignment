package cst8288.group1.ckc.business.training;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.ledger.LedgerBusinessLogic;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.training.TrainingAttendanceDao;
import cst8288.group1.ckc.dataaccess.training.TrainingSessionDao;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.training.TrainingSession;

import java.time.LocalDateTime;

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
     * @param sessionDao storage for training sessions
     * @param attendanceDao storage for attendance
     * @param ledger the ledger that credits trainers
     */
    public TrainingBusinessLogic(TrainingSessionDao sessionDao, TrainingAttendanceDao attendanceDao,
                                 LedgerBusinessLogic ledger) {
        this.sessionDao = sessionDao;
        this.attendanceDao = attendanceDao;
        this.ledger = ledger;
    }

    /**
     * Tells whether a member may use equipment of a category: true when the member attended a
     * training session for that category.
     *
     * @param userId the member
     * @param category the equipment category
     * @return {@code true} if the member is qualified
     * @throws DaoException if reading attendance fails
     */
    public boolean isQualified(int userId, EquipmentCategory category) throws DaoException {
        return true; // TEMPORARY: everyone is qualified until training is implemented (#18)
    }

    /**
     * Schedules a training session.
     *
     * @param trainerId         the trainer who runs the session
     * @param title             the session title
     * @param equipmentCategory the equipment category the session qualifies members for
     * @param scheduledAt       the start date and time, must be in the future
     * @param durationMinutes   the length in minutes, must be more than 0
     * @return the saved session with its generated id (null until #18)
     * @throws ValidationException if the duration or the start time is invalid
     * @throws DaoException        if the session cannot be saved
     */
    public TrainingSession schedule(int trainerId, String title,
                                    EquipmentCategory equipmentCategory,
                                    LocalDateTime scheduledAt,
                                    int durationMinutes) throws ValidationException, DaoException {
        if (durationMinutes <= 0) {
            throw new ValidationException("Duration must be more than 0 minutes");
        }
        if (scheduledAt.isBefore(LocalDateTime.now())) {
            throw new ValidationException("Training must be scheduled in the future");
        }
        return null; // TEMPORARY: Until session add implemented through sessionDao in #18
    }
}