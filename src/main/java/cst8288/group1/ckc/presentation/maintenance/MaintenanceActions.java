package cst8288.group1.ckc.presentation.maintenance;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.presentation.AppServices;
import cst8288.group1.ckc.presentation.FormParams;
import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentStatusLineDTO;
import cst8288.group1.ckc.transferobjects.user.User;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Optional;

/**
 * Maintenance pages: open alerts and tasks, scheduling, taking and completing tasks, and the
 * monthly activity report. Each method matches the Action signature and is registered in Routes.
 *
 * @author Othman Slassi
 */
public final class MaintenanceActions {

    // TEMPORARY: I use Ken (user 4, KITCHEN_TECH) until the login filter puts the user in the session (#12)
    private static final int DEV_TECH_ID = 4;

    private MaintenanceActions() { }

    /**
     * Shows the open alerts and the open tasks.
     *
     * <p>Handles {@code GET /maintenance}. The {@code done} parameter, set by the redirects of the
     * POST actions, lets the view show which change succeeded. The id of the current Kitchen-Tech
     * is passed as {@code devTechId} so the view knows which tasks they can complete.</p>
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @return the maintenance list view
     * @throws DaoException if reading the alerts or the tasks fails
     */
    public static String list(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        request.setAttribute("title", "Maintenance");
        request.setAttribute("alerts", AppServices.MAINTENANCE.getOpenAlerts());
        request.setAttribute("tasks", AppServices.MAINTENANCE.getOpenTasks());
        request.setAttribute("devTechId", DEV_TECH_ID);
        return "maintenance/list";
    }

    /**
     * Validates and schedules a maintenance task from the submitted form.
     *
     * <p>Handles {@code POST /maintenance/schedule}. The {@code alertId} field is optional: blank
     * schedules a task without an alert, otherwise it must be a whole number and the alert is linked
     * to the new task. On success, redirects to the maintenance list. If validation fails, places
     * the message on the request and shows the list again.</p>
     *
     * @param request  the HTTP request containing the equipment id, description, scheduled date and
     *                 time, and optional alert id
     * @param response the HTTP response
     * @return a redirect after successful scheduling, or the maintenance list when validation fails
     * @throws DaoException if saving the task or linking the alert fails
     */
    public static String schedule(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        try {
            int equipmentId = FormParams.requireInt(request.getParameter("equipmentId"), "Equipment id");
            String description = FormParams.requireText(request.getParameter("description"), "Description");
            LocalDateTime scheduledFor = FormParams.requireDateTime(
                    request.getParameter("scheduledFor"), "Date and time");
            Integer alertId = optionalInt(request.getParameter("alertId"), "Alert id");

            AppServices.MAINTENANCE.scheduleTask(equipmentId, description, scheduledFor, alertId);
            return "redirect:/app/maintenance?done=scheduled";
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return list(request, response);
        }
    }

    /**
     * Assigns an open task to the current Kitchen-Tech.
     *
     * <p>Handles {@code POST /maintenance/take}. On success, redirects to the maintenance list. If
     * validation fails, places the message on the request and shows the list again.</p>
     *
     * @param request  the HTTP request containing the task id
     * @param response the HTTP response
     * @return a redirect after the task is taken, or the maintenance list when validation fails
     * @throws DaoException if reading or saving the task fails
     */
    public static String take(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        try {
            int taskId = FormParams.requireInt(request.getParameter("taskId"), "Task id");

            AppServices.MAINTENANCE.takeTask(taskId, DEV_TECH_ID);
            return "redirect:/app/maintenance?done=taken";
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return list(request, response);
        }
    }

    /**
     * Completes a task taken by the current Kitchen-Tech with the minutes worked.
     *
     * <p>Handles {@code POST /maintenance/complete}. On success, redirects to the maintenance list.
     * If validation fails, places the message on the request and shows the list again.</p>
     *
     * @param request  the HTTP request containing the task id and the minutes logged
     * @param response the HTTP response
     * @return a redirect after the task is completed, or the maintenance list when validation fails
     * @throws DaoException if saving the task, the alerts, the credit or the equipment fails
     */
    public static String complete(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        try {
            int taskId = FormParams.requireInt(request.getParameter("taskId"), "Task id");
            int minutes = FormParams.requireInt(request.getParameter("minutesLogged"), "Minutes");

            AppServices.MAINTENANCE.completeTask(taskId, DEV_TECH_ID, minutes);
            return "redirect:/app/maintenance?done=completed";
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return list(request, response);
        }
    }

    /**
     * Shows the activity report in three parts: the credits the current Kitchen-Tech earned in a
     * month by source, the status of every piece of equipment, and the stock level of every
     * consumable.
     *
     * <p>Handles {@code GET /maintenance/report?month=2026-12}. Only Trainers and Kitchen-Techs may
     * see the report: for any other viewer the request receives an error message and the view is
     * shown without data. The {@code month} parameter is optional and defaults to the current month.
     * If it is not a valid year-month, the request receives an error message and the report uses the
     * current month. If the equipment status report fails validation, its message is shown and the
     * equipment part is empty, so the rest of the report still shows.</p>
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @return the activity report view
     * @throws DaoException if reading the viewer, the ledger transactions or the stock levels fails
     */
    public static String report(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        request.setAttribute("title", "Activity report");
        if (!canSeeReport()) {
            request.setAttribute("error", "Only Trainers and Kitchen-Techs can see the activity report");
            return "maintenance/report";
        }

        YearMonth currentMonth = YearMonth.now();
        String inputMonth = request.getParameter("month");
        if (inputMonth != null && !inputMonth.isBlank()) {
            try {
                currentMonth = YearMonth.parse(inputMonth);
            } catch (DateTimeParseException e) {
                // Shows the error and falls back to the current month instead of failing the page
                request.setAttribute("error", "Month must look like 2026-12");
            }
        }

        request.setAttribute("month", currentMonth);
        request.setAttribute("report", AppServices.MAINTENANCE.getActivityReport(DEV_TECH_ID, currentMonth));

        List<EquipmentStatusLineDTO> equipment;
        try {
            equipment = AppServices.EQUIPMENT.getStatusReport();
        } catch (ValidationException e) {
            // Shows the error and an empty equipment table instead of failing the page
            request.setAttribute("error", e.getMessage());
            equipment = List.of();
        }
        request.setAttribute("equipment", equipment);
        request.setAttribute("stock", AppServices.INVENTORY.getInventoryReport());
        return "maintenance/report";
    }

    /**
     * Tells whether the viewer may see the activity report: only Trainers and Kitchen-Techs may.
     *
     * @return {@code true} if the viewer is a Trainer or a Kitchen-Tech
     * @throws DaoException if reading the viewer fails
     */
    private static boolean canSeeReport() throws DaoException {
        // TEMPORARY: checks DEV_TECH_ID until the login filter puts the logged-in user in the session (#12)
        try {
            Optional<User> viewer = AppServices.USERS.findById(DEV_TECH_ID);
            return viewer.isPresent()
                    && (viewer.get().getRole() == Role.TRAINER || viewer.get().getRole() == Role.KITCHEN_TECH);
        } catch (ValidationException e) {
            return false;
        }
    }

    /**
     * Returns an optional whole number: blank means no value.
     *
     * @param raw the submitted value, may be null
     * @param label the field name shown to the user
     * @return the number, or {@code null} when the value is missing or blank
     * @throws ValidationException if the value is given but is not a whole number
     */
    private static Integer optionalInt(String raw, String label) throws ValidationException {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        return FormParams.requireInt(raw, label);
    }
}
