package cst8288.group1.ckc.business.maintenance;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.equipment.EquipmentDAO;
import cst8288.group1.ckc.transferobjects.enums.AlertReason;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.maintenance.MaintenanceAlert;
import java.util.Objects;

/**
 * Observer that takes a piece of equipment out of service when a sensor reports a fault.
 *
 * <p>For a {@code DIAGNOSTIC} alert (a sensor reports a fault) it sets the equipment's status to
 * {@code DOWN_FOR_MAINTENANCE}, so members cannot check it in until a Kitchen-Tech completes the
 * task; a repeated alert changes nothing. A {@code WEAR} alert is only a warning and is ignored, so
 * the equipment stays available until a Kitchen-Tech schedules and completes the task.</p>
 *
 * <p>Depends on: equipment module, {@link EquipmentDAO#updateStatus(int, EquipmentStatus)}.</p>
 *
 * @author Othman Slassi
 */
public class EquipmentStatusUpdater implements MaintenanceObserver {

    private final EquipmentDAO equipmentDAO;

    /**
     * Creates the updater on top of the equipment DAO.
     *
     * @param equipmentDAO the DAO that saves the equipment status; a fake one in unit tests
     * @throws NullPointerException if {@code equipmentDAO} is {@code null}
     */
    public EquipmentStatusUpdater(EquipmentDAO equipmentDAO) {
        this.equipmentDAO = Objects.requireNonNull(equipmentDAO, "equipmentDAO");
    }

    /**
     * Sets the status of the alert's equipment to {@code DOWN_FOR_MAINTENANCE} when the alert is a
     * {@code DIAGNOSTIC} alert.
     *
     * <p>For a {@code DIAGNOSTIC} alert (a sensor reports a fault) the equipment is taken out of
     * service, so members cannot check it in until a Kitchen-Tech completes the task; a repeated
     * alert changes nothing because the equipment is already down for maintenance. A {@code WEAR}
     * alert is only a warning and is ignored, so the equipment stays available until a
     * Kitchen-Tech schedules and completes the task.</p>
     *
     * <p>Depends on: equipment module,
     * {@link EquipmentDAO#updateStatus(int, EquipmentStatus)} with the alert's
     * {@code equipment_id} and {@link EquipmentStatus#DOWN_FOR_MAINTENANCE}.</p>
     *
     * @param alert the alert raised by the monitor
     * @throws DaoException if the status cannot be saved
     */
    @Override
    public void onMaintenanceNeeded(MaintenanceAlert alert) throws DaoException {
        if (alert.getReason() == AlertReason.DIAGNOSTIC) {
            equipmentDAO.updateStatus(alert.getEquipmentId(), EquipmentStatus.DOWN_FOR_MAINTENANCE);
        }
    }
}
