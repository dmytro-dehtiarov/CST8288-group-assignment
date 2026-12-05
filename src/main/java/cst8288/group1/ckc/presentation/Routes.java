package cst8288.group1.ckc.presentation;

import cst8288.group1.ckc.presentation.equipment.EquipmentActions;
import cst8288.group1.ckc.presentation.equipment.EquipmentSessionActions;
import cst8288.group1.ckc.presentation.inventory.InventoryActions;
import cst8288.group1.ckc.presentation.ledger.LedgerActions;
import cst8288.group1.ckc.presentation.maintenance.MaintenanceActions;
import cst8288.group1.ckc.presentation.training.TrainingActions;

import java.util.HashMap;
import java.util.Map;

/**
 * Maps an HTTP method and a path after {@code /app} to the action that handles it.
 * Each module adds its routes in its own block below.
 *
 * @author Dmytro Dehtiarov
 */
public final class Routes {

    private static final Map<String, Action> ROUTES = new HashMap<>();

    static {
        // ---- shared
        add("GET", "/", (req, resp) -> "home");

        // ---- user
        // ---- inventory
        add("GET", "/inventory", InventoryActions::index);
        add("POST", "/inventory/donate", InventoryActions::donate);
        add("POST", "/inventory/use", InventoryActions::use);
        add("GET", "/inventory/report", InventoryActions::report);
        // ---- ledger
        add("GET", "/ledger/statement", LedgerActions::statement);
        add("POST", "/ledger/pay", LedgerActions::pay);
        // ---- training
        add("GET", "/training/new", TrainingActions::newSessionForm);
        add("POST", "/training/schedule", TrainingActions::schedule);
        add("GET", "/training", TrainingActions::list);
        add("POST", "/training/attendance", TrainingActions::recordAttendance);
        // ---- equipment
        add("GET", "/equipment/register", EquipmentActions::registrationForm);
        add("POST", "/equipment/register", EquipmentActions::register);
        add("GET", "/equipment/sessions", EquipmentSessionActions::sessions);
        add("POST", "/equipment/checkin", EquipmentSessionActions::checkIn);
        add("POST", "/equipment/checkout", EquipmentSessionActions::checkOut);
        // ---- maintenance
        add("GET", "/maintenance", MaintenanceActions::list);
        add("POST", "/maintenance/schedule", MaintenanceActions::schedule);
        add("POST", "/maintenance/take", MaintenanceActions::take);
        add("POST", "/maintenance/complete", MaintenanceActions::complete);
        add("GET", "/maintenance/report", MaintenanceActions::report);
    }

    private Routes() { }

    private static void add(String method, String path, Action action) {
        if (ROUTES.put(method + " " + path, action) != null) {
            // Fails at startup if there is duplicate route
            throw new IllegalStateException("Duplicate route: " + method + " " + path);
        }
    }

    /**
     * Finds the action for a request.
     *
     * @param method the HTTP method, for example {@code "GET"}
     * @param pathInfo the part of the URL after {@code /app}; {@code null} means the root
     * @return the action, or {@code null} when no route matches
     */
    public static Action find(String method, String pathInfo) {
        String path = (pathInfo == null || pathInfo.isEmpty()) ? "/" : pathInfo;
        return ROUTES.get(method + " " + path);
    }
}