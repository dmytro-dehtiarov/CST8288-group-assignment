package cst8288.group1.ckc.presentation.equipment;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.presentation.AppServices;
import cst8288.group1.ckc.presentation.FormParams;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;

/**
 * Equipment registration and listing actions. Each method matches the Action signature
 * and is registered in Routes.
 *
 * @author Andrew Caelan Roberge-Toll
 */
public final class EquipmentActions {

    private EquipmentActions() { }

    /**
     * Shows the equipment registration form and the current equipment list.
     *
     * <p>Handles {@code GET /equipment/register}. Supplies equipment categories and the
     * equipment list to the view.</p>
     *
     * @param request the HTTP request
     * @param response the HTTP response
     * @return the registration view, or {@code null} if access is denied
     * @throws DaoException if reading the equipment fails
     */
    public static String registrationForm(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        return populateForm(request);
    }

    /**
     * Validates and registers equipment from the submitted form.
     *
     * <p>Handles {@code POST /equipment/register}. On success, redirects to the registration
     * page so the equipment list is refreshed. On validation failure, puts the message on
     * the request and redisplays the form and list.</p>
     *
     * @param request the HTTP request containing the equipment registration fields
     * @param response the HTTP response
     * @return a redirect on success, the registration view on validation failure,
     *         or {@code null} if access is denied
     * @throws DaoException if reading or saving equipment fails
     */
    public static String register(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        try {
            String assetTag = FormParams.requireText(request.getParameter("assetTag"), "Asset tag");
            String make = FormParams.requireText(request.getParameter("make"), "Make");
            String model = FormParams.requireText(request.getParameter("model"), "Model");
            EquipmentCategory category = FormParams.requireEnum(
                    request.getParameter("category"), EquipmentCategory.class, "Category");
            BigDecimal rate = FormParams.requirePositiveDecimal(
                    request.getParameter("creditRatePerHour"), "Credit rate per hour");
            int threshold = FormParams.requireInt(
                    request.getParameter("maintenanceThresholdHours"), "Service threshold");
            AppServices.EQUIPMENT.registerEquipment(assetTag, make, model, category, rate, threshold);
            return "redirect:/app/equipment/register?registered=1";
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return populateForm(request);
        }
    }

    /**
     * Loads the data needed to display the registration page.
     *
     * @param request the HTTP request receiving the view attributes
     * @return the registration view
     * @throws DaoException if reading the equipment fails
     */
    private static String populateForm(HttpServletRequest request) throws DaoException {
        request.setAttribute("title", "Register equipment");
        request.setAttribute("categories", EquipmentCategory.values());
        request.setAttribute("equipment", AppServices.EQUIPMENT.getAllEquipment());
        return "equipment/registerequipment";
    }
}
