package cst8288.group1.ckc.presentation;

import cst8288.group1.ckc.presentation.equipment.EquipmentActions;
import cst8288.group1.ckc.presentation.equipment.EquipmentSessionActions;
import cst8288.group1.ckc.presentation.inventory.InventoryActions;
import cst8288.group1.ckc.presentation.ledger.LedgerActions;
import cst8288.group1.ckc.presentation.maintenance.MaintenanceActions;
import cst8288.group1.ckc.presentation.training.TrainingActions;
import cst8288.group1.ckc.presentation.user.UserActions;
import cst8288.group1.ckc.transferobjects.user.User;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Predicate;

/**
 * Maps an HTTP method and a path after {@code /app} to the action that handles it.
 * Each module adds its routes in its own block below.
 *
 * @author Dmytro Dehtiarov
 */
public final class Routes {
    public record Route(Action action, Predicate<User> allowed) {}
    private static final Map<String, Route> ROUTES = new HashMap<>();
    private static final Predicate<User> ANY_USER = user -> true;
    private static final Predicate<User> STAFF = user -> user.canScheduleTraining() || user.canRegisterEquipment();

    static {
        // ---- shared, public
        add("GET", "/", (req, resp) -> "home");
        add("GET", "/login", UserActions::loginPage);
        add("GET", "/dev-login", UserActions::devLogin);
        add("POST", "/logout", UserActions::logout);
        add("POST", "/login", UserActions::login);
        add("GET", "/register", UserActions::registerPage);
        add("POST", "/register", UserActions::register);
        // ---- inventory, everyone donates and uses, staff can see the report
        add("GET", "/inventory", InventoryActions::index);
        add("POST", "/inventory/donate", InventoryActions::donate);
        add("POST", "/inventory/use", InventoryActions::use);
        add("GET", "/inventory/report", InventoryActions::report, STAFF);
        // ---- ledger, everyone sees and pays their own statement
        add("GET", "/ledger/statement", LedgerActions::statement);
        add("POST", "/ledger/pay", LedgerActions::pay);
        // ---- training, trainers only
        add("GET", "/training/new", TrainingActions::newSessionForm, User::canScheduleTraining);
        add("POST", "/training/schedule", TrainingActions::schedule, User::canScheduleTraining);
        add("GET", "/training", TrainingActions::list, User::canScheduleTraining);
        add("POST", "/training/attendance", TrainingActions::recordAttendance, User::canScheduleTraining);
        // ---- equipment, everyone checks in and out, Kitchen tech register equipment
        add("GET", "/equipment/register", EquipmentActions::registrationForm, User::canRegisterEquipment);
        add("POST", "/equipment/register", EquipmentActions::register, User::canRegisterEquipment);
        add("GET", "/equipment/sessions", EquipmentSessionActions::sessions);
        add("POST", "/equipment/checkin", EquipmentSessionActions::checkIn);
        add("POST", "/equipment/checkout", EquipmentSessionActions::checkOut);
        // ---- maintenance, Kitchen Tech, the activity report is for staff
        add("GET", "/maintenance", MaintenanceActions::list, User::canRegisterEquipment);
        add("POST", "/maintenance/schedule", MaintenanceActions::schedule, User::canRegisterEquipment);
        add("POST", "/maintenance/take", MaintenanceActions::take, User::canRegisterEquipment);
        add("POST", "/maintenance/complete", MaintenanceActions::complete, User::canRegisterEquipment);
        add("GET", "/maintenance/report", MaintenanceActions::report, STAFF);
    }

    private Routes() { }

    // I keep this for routes every logged-in user may use, so existing add(...) calls don't change
    private static void add(String method, String path, Action action) {
        add(method, path, action, ANY_USER);
    }

    private static void add(String method, String path, Action action, Predicate<User> allowed) {
        if (ROUTES.put(method + " " + path, new Route(action, allowed)) != null) {
            throw new IllegalStateException("Duplicate route: " + method + " " + path);
        }
    }

    /**
     * Finds the route for a request.
     *
     * @param method   the HTTP method
     * @param pathInfo the part of the URL after /app; null means the root
     * @return the route, or null if none matches
     */
    public static Route find(String method, String pathInfo) {
        String path = (pathInfo == null || pathInfo.isEmpty()) ? "/" : pathInfo;
        return ROUTES.get(method + " " + path);
    }
}