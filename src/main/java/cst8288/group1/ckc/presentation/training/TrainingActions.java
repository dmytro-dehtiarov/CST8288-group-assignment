package cst8288.group1.ckc.presentation.training;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.presentation.AppServices;
import cst8288.group1.ckc.presentation.CurrentUser;
import cst8288.group1.ckc.presentation.FormParams;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.training.TrainingSession;
import cst8288.group1.ckc.transferobjects.user.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Presentation actions for scheduling training sessions.
 *
 * @author Dmytro Dehtiarov
 */
public final class TrainingActions {

    private TrainingActions() { }

    /**
     * Shows the form for scheduling a training session.
     *
     * <p>Provides the available equipment categories to the view.</p>
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @return the training form view
     */
    public static String newSessionForm(HttpServletRequest request, HttpServletResponse response) {
        request.setAttribute("title", "Schedule training");
        request.setAttribute("categories", EquipmentCategory.values());
        return "training/new";
    }

    /**
     * Validates and schedules a training session from the submitted form.
     *
     * <p>On success, redirects to the scheduling form. If form validation fails, places the
     * validation message on the request and redisplays the form.</p>
     *
     * @param request the HTTP request containing the title, category, scheduled date and time,
     *                and duration in minutes
     * @param response the HTTP response
     * @return a redirect after successful scheduling, or the training form when validation fails
     * @throws DaoException if saving the training session fails
     */
    public static String schedule(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        int userId = CurrentUser.id(request);
        try {
            String title = FormParams.requireText(request.getParameter("title"), "Title");
            EquipmentCategory category = FormParams.requireEnum(
                    request.getParameter("category"), EquipmentCategory.class, "Category");
            LocalDateTime scheduledAt = FormParams.requireDateTime(
                    request.getParameter("scheduledAt"), "Date and time");
            int duration = FormParams.requireInt(request.getParameter("durationMinutes"), "Duration");

            AppServices.TRAINING.schedule(userId, title, category, scheduledAt, duration);
            return "redirect:/app/training?scheduled=1";
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return newSessionForm(request, response);
        }
    }

    /**
     * Shows the trainer's sessions. Sessions that have started get a form to record attendance.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @return the training list view
     * @throws DaoException if reading fails
     */
    public static String list(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        int userId = CurrentUser.id(request);
        List<TrainingSession> sessionList = AppServices.TRAINING.getSessionsForTrainer(userId);
        LocalDateTime now = LocalDateTime.now();

        Map<Integer, Integer> attendeeCounts = new HashMap<>();
        Set<Integer> startedIds = new HashSet<>();
        for (TrainingSession session : sessionList) {
            attendeeCounts.put(
                    session.trainingId(),
                    AppServices.TRAINING.getAttendance(session.trainingId()).size()
            );
            if (!session.scheduledAt().isAfter(now)) {
                startedIds.add(session.trainingId());
            }
        }

        request.setAttribute("title", "Training session");
        request.setAttribute("sessions", sessionList);
        request.setAttribute("attendeeCounts", attendeeCounts);
        request.setAttribute("startedIds", startedIds);
        return "training/list";
    }

    /**
     * Records that a member attended a session, found by email.
     *
     * @param request  the HTTP request with trainingId and email
     * @param response the HTTP response
     * @return a redirect to the list, or the list with an error
     * @throws DaoException if reading or saving fails
     */
    public static String recordAttendance(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        int userId = CurrentUser.id(request);
        try {
            int trainingId = FormParams.requireInt(request.getParameter("trainingId"), "Training");
            String email = FormParams.requireText(request.getParameter("email"), "Member email");
            User member = AppServices.USERS.findByEmail(email)
                    .orElseThrow(() -> new ValidationException("No member with email " + email));
            AppServices.TRAINING.recordAttendance(userId, trainingId, member.getUserId());
            return "redirect:/app/training?recorded=1";
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return list(request, response);
        }
    }
}
