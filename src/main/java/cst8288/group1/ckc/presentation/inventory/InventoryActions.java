package cst8288.group1.ckc.presentation.inventory;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.equipment.EquipmentBusinessLogic;
import cst8288.group1.ckc.business.inventory.InventoryBusinessLogic;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.presentation.AppServices;
import cst8288.group1.ckc.presentation.FormParams;
import cst8288.group1.ckc.transferobjects.equipment.UsageSessionDTO;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.math.BigDecimal;
import java.util.List;

/**
 * Inventory pages: current stock with donate/use forms, and the inventory report.
 * Each public static method matches the {@link cst8288.group1.ckc.presentation.Action} signature
 * and is registered in {@link cst8288.group1.ckc.presentation.Routes}.
 *
 * @author Sam Corbett
 */
public final class InventoryActions {

    // TEMPORARY: use user 1 until the login filter puts the current user in the session (#12).
    private static final int DEV_USER_ID = 1;

    private InventoryActions() { }

    /**
     * Shows the inventory stock list and the donate / use forms.
     *
     * <p>Handles {@code GET /inventory}.</p>
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @return the inventory view
     * @throws DaoException if reading consumables, donations, or usages fails
     */
    public static String index(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        return loadInventory(request, AppServices.INVENTORY);
    }

    static String loadInventory(HttpServletRequest request, InventoryBusinessLogic inventoryLogic)
            throws DaoException {
        request.setAttribute("title", "Inventory");
        request.setAttribute("items", inventoryLogic.getInventoryReport());
        return "inventory/inventory";
    }

    /**
     * Validates and records a consumable donation.
     *
     * <p>Handles {@code POST /inventory/donate}.</p>
     *
     * @param request  the HTTP request containing {@code consumableId} and {@code quantity}
     * @param response the HTTP response
     * @return a redirect on success, or the inventory view on validation failure
     * @throws DaoException if saving the donation or ledger transaction fails
     */
    public static String donate(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        return performDonate(request, AppServices.INVENTORY);
    }

    static String performDonate(HttpServletRequest request, InventoryBusinessLogic inventoryLogic)
            throws DaoException {
        try {
            int consumableId = FormParams.requireInt(
                    request.getParameter("consumableId"), "Consumable");
            BigDecimal quantity = FormParams.requirePositiveDecimal(
                    request.getParameter("quantity"), "Quantity");
            inventoryLogic.donate(DEV_USER_ID, consumableId, quantity);
            return "redirect:/app/inventory?done=donated";
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return loadInventory(request, inventoryLogic);
        }
    }

    /**
     * Validates and records a consumable usage, attaching the user's active equipment session
     * if one exists.
     *
     * <p>Handles {@code POST /inventory/use}.</p>
     *
     * @param request  the HTTP request containing {@code consumableId} and {@code quantity}
     * @param response the HTTP response
     * @return a redirect on success, or the inventory view on validation failure
     * @throws DaoException if querying sessions or saving the usage or ledger transaction fails
     */
    public static String use(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        return performUse(request, AppServices.INVENTORY, AppServices.EQUIPMENT);
    }

    static String performUse(HttpServletRequest request,
                             InventoryBusinessLogic inventoryLogic,
                             EquipmentBusinessLogic equipmentLogic)
            throws DaoException {
        try {
            int consumableId = FormParams.requireInt(
                    request.getParameter("consumableId"), "Consumable");
            BigDecimal quantity = FormParams.requirePositiveDecimal(
                    request.getParameter("quantity"), "Quantity");

            List<UsageSessionDTO> activeSessions = equipmentLogic.findActiveSession(DEV_USER_ID);
            Integer sessionId = activeSessions.isEmpty()
                    ? null
                    : activeSessions.get(0).getSessionId();

            inventoryLogic.use(DEV_USER_ID, consumableId, quantity, sessionId);
            return "redirect:/app/inventory?done=used";
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return loadInventory(request, inventoryLogic);
        }
    }

    /**
     * Shows the inventory report with stock levels, 30-day consumption rates,
     * projected days until depletion, and reorder-level flags.
     *
     * <p>Handles {@code GET /inventory/report}.</p>
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @return the inventory report view
     * @throws DaoException if reading inventory data fails
     */
    public static String report(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        return loadReport(request, AppServices.INVENTORY);
    }

    static String loadReport(HttpServletRequest request, InventoryBusinessLogic inventoryLogic)
            throws DaoException {
        request.setAttribute("title", "Inventory report");
        request.setAttribute("report", inventoryLogic.getInventoryReport());
        return "inventory/report";
    }
}
