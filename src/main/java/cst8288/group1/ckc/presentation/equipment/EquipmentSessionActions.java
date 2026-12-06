package cst8288.group1.ckc.presentation.equipment;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.equipment.EquipmentBusinessLogic;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.presentation.AppServices;
import cst8288.group1.ckc.presentation.CurrentUser;
import cst8288.group1.ckc.presentation.FormParams;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Equipment check-in, checkout and active session actions.
 * Each method matches the Action signature and is registered in Routes.
 *
 * @author Andrew Caelan Roberge-Toll
 */
public final class EquipmentSessionActions {

    private EquipmentSessionActions() { }

    /**
     * Shows the current user's active sessions and the check-in form.
     *
     * <p>Handles {@code GET /equipment/sessions}. Supplies the sessions and a map of equipment
     * ids to categories, available equipment, and the equipment status report to the view.</p>
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @return the equipment sessions view
     * @throws DaoException if reading session or equipment data fails
     */
    public static String sessions(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        return loadSessions(request, AppServices.EQUIPMENT);
    }

    // Supplies a service explicitly so the presentation behavior can be tested independently.
    static String loadSessions(HttpServletRequest request, EquipmentBusinessLogic equipmentLogic)
            throws DaoException {
        int userId = CurrentUser.id(request);
        request.setAttribute("title", "Equipment sessions");
        try {
            request.setAttribute("activeSessions", equipmentLogic.findActiveSession(userId));
            request.setAttribute("equipmentStatusReport", equipmentLogic.getStatusReport());
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return "equipment/sessions";
        }
        Map<Integer, EquipmentCategory> categories = new HashMap<>();
        List<EquipmentDTO> availableEquipment = new ArrayList<>();
        for (EquipmentDTO equipment : equipmentLogic.getAllEquipment()) {
            categories.put(equipment.getEquipmentId(), equipment.getCategory());
            if (equipment.getStatus() == EquipmentStatus.AVAILABLE) {
                availableEquipment.add(equipment);
            }
        }
        request.setAttribute("equipmentCategories", categories);
        request.setAttribute("availableEquipment", availableEquipment);
        return "equipment/sessions";
    }

    /**
     * Checks the current user in to the submitted equipment.
     *
     * <p>Handles {@code POST /equipment/checkin}. Redirects to the sessions page on success;
     * on validation failure, displays the message and reloads the page data.</p>
     *
     * @param request the HTTP request containing the equipment id
     * @param response the HTTP response
     * @return a redirect on success, or the sessions view on validation failure
     * @throws DaoException if accessing or saving equipment or session data fails
     */
    public static String checkIn(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        return performCheckIn(request, AppServices.EQUIPMENT);
    }

    static String performCheckIn(HttpServletRequest request, EquipmentBusinessLogic equipmentLogic)
            throws DaoException {
        int userId = CurrentUser.id(request);
        try {
            int equipmentId = FormParams.requireInt(request.getParameter("equipmentId"), "Equipment id");
            equipmentLogic.checkIn(userId, equipmentId);
            return "redirect:/app/equipment/sessions?done=checkedin";
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return loadSessions(request, equipmentLogic);
        }
    }

    /**
     * Checks the current user out of the submitted active session.
     *
     * <p>Handles {@code POST /equipment/checkout}. The business logic verifies that the session
     * belongs to the user. Redirects on success or reloads the page after validation failure.</p>
     *
     * @param request the HTTP request containing the session id
     * @param response the HTTP response
     * @return a redirect on success, or the sessions view on validation failure
     * @throws DaoException if accessing or saving session, equipment or ledger data fails
     */
    public static String checkOut(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        return performCheckOut(request, AppServices.EQUIPMENT);
    }

    static String performCheckOut(HttpServletRequest request, EquipmentBusinessLogic equipmentLogic)
            throws DaoException {
        int userId = CurrentUser.id(request);
        try {
            int sessionId = FormParams.requireInt(request.getParameter("sessionId"), "Session id");
            equipmentLogic.checkOut(userId, sessionId);
            return "redirect:/app/equipment/sessions?done=checkedout";
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return loadSessions(request, equipmentLogic);
        }
    }
}
