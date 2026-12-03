package cst8288.group1.ckc.presentation.training;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.presentation.AppServices;
import cst8288.group1.ckc.presentation.FormParams;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.time.LocalDateTime;

/**
 * Presentation actions for scheduling training sessions.
 *
 * @author Dmytro Dehtiarov
 */
public final class TrainingActions {
    // TEMPORARY: I use Tara (user 3, TRAINER) until the login filter is in (#12)
    private static final int DEV_TRAINER_ID = 3;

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
        try {
            String title = FormParams.requireText(request.getParameter("title"), "Title");
            EquipmentCategory category = FormParams.requireEnum(
                    request.getParameter("category"), EquipmentCategory.class, "Category");
            LocalDateTime scheduledAt = FormParams.requireDateTime(
                    request.getParameter("scheduledAt"), "Date and time");
            int duration = FormParams.requireInt(request.getParameter("durationMinutes"), "Duration");

            AppServices.TRAINING.schedule(DEV_TRAINER_ID, title, category, scheduledAt, duration);
            // TEMPORARY: Redirects back to the form until the sessions list page exists
            return "redirect:/app/training/new?scheduled=1";
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return newSessionForm(request, response);
        }
    }
}
