package cst8288.group1.ckc.presentation;

import cst8288.group1.ckc.business.equipment.EquipmentBusinessLogic;
import cst8288.group1.ckc.business.inventory.InventoryBusinessLogic;
import cst8288.group1.ckc.business.ledger.LedgerBusinessLogic;
import cst8288.group1.ckc.business.maintenance.EquipmentStatusUpdater;
import cst8288.group1.ckc.business.maintenance.MaintenanceAlertLog;
import cst8288.group1.ckc.business.maintenance.MaintenanceBusinessLogic;
import cst8288.group1.ckc.business.maintenance.MaintenanceMonitor;
import cst8288.group1.ckc.business.training.TrainingBusinessLogic;
import cst8288.group1.ckc.business.user.UserBusinessLogic;
import cst8288.group1.ckc.business.user.UserFactory;
import cst8288.group1.ckc.dataaccess.equipment.EquipmentDAOImpl;
import cst8288.group1.ckc.dataaccess.equipment.UsageSessionDAOImpl;
import cst8288.group1.ckc.dataaccess.inventory.ConsumableDaoImpl;
import cst8288.group1.ckc.dataaccess.inventory.ConsumableUsageDaoImpl;
import cst8288.group1.ckc.dataaccess.inventory.DonationDaoImpl;
import cst8288.group1.ckc.dataaccess.ledger.TransactionDaoImpl;
import cst8288.group1.ckc.dataaccess.maintenance.MaintenanceAlertDao;
import cst8288.group1.ckc.dataaccess.maintenance.MaintenanceAlertDaoImpl;
import cst8288.group1.ckc.dataaccess.maintenance.MaintenanceTaskDaoImpl;
import cst8288.group1.ckc.dataaccess.training.TrainingAttendanceDaoImpl;
import cst8288.group1.ckc.dataaccess.training.TrainingSessionDaoImpl;
import cst8288.group1.ckc.dataaccess.user.UserDaoImpl;

/**
 * Creates every business logic object once and shares it with all actions.
 * Fields are declared in dependency order: a service comes after the services it needs.
 * Business logic and DAO classes must not keep request data in fields,
 * because one instance serves all requests.
 *
 * @author Dmytro Dehtiarov
 */
public final class AppServices {

    /** Ledger service. */
    public static final LedgerBusinessLogic LEDGER =
            new LedgerBusinessLogic(new TransactionDaoImpl());

    /** Training service. */
    public static final TrainingBusinessLogic TRAINING = new TrainingBusinessLogic(
            new TrainingSessionDaoImpl(), new TrainingAttendanceDaoImpl(), LEDGER);

    /** User service. */
    public static final UserBusinessLogic USERS =
            new UserBusinessLogic(new UserDaoImpl(), new UserFactory());

    /** Inventory service. */
    public static final InventoryBusinessLogic INVENTORY = new InventoryBusinessLogic(
            new ConsumableDaoImpl(),
            new DonationDaoImpl(),
            new ConsumableUsageDaoImpl(),
            LEDGER);

    // maintenance
    private static final MaintenanceAlertDao ALERT_DAO = new MaintenanceAlertDaoImpl();

    /** Maintenance tasks and alerts service. */
    public static final MaintenanceBusinessLogic MAINTENANCE =
            new MaintenanceBusinessLogic(new MaintenanceTaskDaoImpl(), ALERT_DAO, new EquipmentDAOImpl(), LEDGER);

    /** Observer subject that raises maintenance alerts. */
    public static final MaintenanceMonitor MONITOR = new MaintenanceMonitor();

    static {
        // Registers the observers once, before any request can reach the monitor
        MONITOR.addObserver(new MaintenanceAlertLog(ALERT_DAO));
        MONITOR.addObserver(new EquipmentStatusUpdater(new EquipmentDAOImpl()));
    }

    /** Equipment service. */
    public static final EquipmentBusinessLogic EQUIPMENT = new EquipmentBusinessLogic(
                    new EquipmentDAOImpl(),
                    new UsageSessionDAOImpl(),
                    LEDGER,
                    TRAINING,
                    MONITOR);

    private AppServices() { }
}
