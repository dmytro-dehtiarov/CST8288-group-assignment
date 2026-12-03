/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package cst8288.group1.ckc.business.equipment;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.ledger.LedgerBusinessLogic;
import cst8288.group1.ckc.business.maintenance.DiagnosticsSource;
import cst8288.group1.ckc.business.maintenance.MaintenanceMonitor;
import cst8288.group1.ckc.business.training.TrainingBusinessLogic;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.equipment.EquipmentDAO;
import cst8288.group1.ckc.dataaccess.equipment.UsageSessionDAO;
import cst8288.group1.ckc.transferobjects.enums.AlertReason;
import cst8288.group1.ckc.transferobjects.enums.EquipmentCategory;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentFaultRecord;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentStatusLineDTO;
import cst8288.group1.ckc.transferobjects.equipment.UsageSessionDTO;
import cst8288.group1.ckc.transferobjects.maintenance.MaintenanceAlert;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Coordinates equipment registration, usage sessions, and status reporting.
 * Registration and check-in save records; other operations are currently placeholders.
 *
 * @author Andrew Caelan Roberge-Toll
 */
public class EquipmentBusinessLogic {
    
    private final EquipmentDAO equipmentDAO;
    private final UsageSessionDAO usageSessionDAO;
    private final LedgerBusinessLogic ledgerLogic;
    private final TrainingBusinessLogic trainingLogic;
    private final MaintenanceMonitor maintenanceMonitor;
    
    /**
     * Creates business logic using the supplied dependencies.
     *
     * @param equipmentDAO the equipment data access object
     * @param usageSessionDAO the usage session data access object
     * @param ledgerLogic the ledger business logic
     * @param trainingLogic the training business logic
     * @param maintenanceMonitor the maintenance monitor
     */
    public EquipmentBusinessLogic(EquipmentDAO equipmentDAO, UsageSessionDAO usageSessionDAO, LedgerBusinessLogic ledgerLogic, TrainingBusinessLogic trainingLogic, MaintenanceMonitor maintenanceMonitor) {
        this.equipmentDAO = equipmentDAO;
        this.usageSessionDAO = usageSessionDAO;
        this.ledgerLogic = ledgerLogic;
        this.trainingLogic = trainingLogic;
        this.maintenanceMonitor = maintenanceMonitor;
    }
    
    /**
     * Registers equipment after checking that its asset tag is not already in use.
     *
     * @param assetTag the equipment asset tag
     * @param make the equipment make
     * @param model the equipment model
     * @param category the equipment category
     * @param creditRatePerHour the hourly credit rate
     * @param maintenanceThresholdHours the maintenance threshold in hours
     * @throws ValidationException if the asset tag is already in use or a required field is missing
     * @throws DaoException if the lookup or insert fails
     */
    public void registerEquipment(String assetTag, String make, String model, EquipmentCategory category, BigDecimal creditRatePerHour, int maintenanceThresholdHours) throws ValidationException, DaoException {
        
        if (assetTag == null || assetTag.isBlank()) {
                throw new ValidationException("Asset tag is required");
        }
        
        if (make == null || make.isBlank()) {
            throw new ValidationException("Make is required");
        }
        if (model == null || model.isBlank()) {
            throw new ValidationException("Model is required");
        }
        if (category == null) {
            throw new ValidationException("Category is required");
        }
        if (creditRatePerHour == null) {
            throw new ValidationException("Credit rate per hour is required");
        }
        if (maintenanceThresholdHours <= 0) {
            throw new ValidationException("Maintenance Threshold Hours must be greater than 0.");
        }
        
        if (creditRatePerHour.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Credit rate per hour is less than or equal to 0.");
        }
        
        if (equipmentDAO.getEquipmentByAssetTag(assetTag) != null) {
            throw new ValidationException("Asset tag is already in use");
        }

        // calls builder to build
        EquipmentDTO equipment = new EquipmentDTO.Builder()
                .assetTag(assetTag)
                .make(make)
                .model(model)
                .category(category)
                .creditRatePerHour(creditRatePerHour)
                .maintenanceThresholdHours(maintenanceThresholdHours)
                .build();
        
        // calls add method
        equipmentDAO.createEquipment(equipment);
        
    }
    
    /**
     * Opens an equipment usage session after checking availability, training and maintenance.
     *
     * <p>The equipment must exist, be available, and have no active session; the user must
     * be qualified for its category. The sensor reading and completed usage hours since the
     * last service are passed to the maintenance monitor after setting the equipment to
     * {@code IN_USE}. A diagnostic alert prevents the session from being created; a wear
     * alert is a warning and does not prevent check-in.</p>
     *
     * @param userId the id of the user opening the session
     * @param equipmentId the id of the equipment being used
     * @return the saved session, including its generated id
     * @throws ValidationException if the equipment is unavailable, the user is not qualified,
     *     or a diagnostic alert is raised
     * @throws DaoException if equipment, maintenance or session data cannot be accessed
     */
    public UsageSessionDTO checkIn(int userId, int equipmentId) throws ValidationException, DaoException {
        
        // Verify that the equipment exists and can be used.
        EquipmentDTO validEquipment = equipmentDAO.getEquipmentById(equipmentId);
        
        if (validEquipment == null) {
            throw new ValidationException("Equipment does not exist in the system.");
        }
        if (validEquipment.getStatus() != EquipmentStatus.AVAILABLE) {
            throw new ValidationException("Equipment is not available.");
        }
        
        // Reject equipment that already has an active session.
        UsageSessionDTO currentSession = usageSessionDAO.findActiveSessionByEquipment(equipmentId);
        
        if (currentSession != null) {
            throw new ValidationException("Equipment currently has an active session");
        }
        
        // Check the user's training for this equipment category.
        boolean isQualified = trainingLogic.isQualified(userId, validEquipment.getCategory());
        
        if (!isQualified) {
            throw new ValidationException("User is not trained on that piece of equipment");
        }
        
        // Read the sensor and calculate completed usage since the last service.
        DiagnosticsSource sensor = new EquipmentAdapter(validEquipment.getCategory());
        EquipmentFaultRecord reading = sensor.getStatus();

        double hoursSinceService = usageSessionDAO.getUsageHoursSince(
                equipmentId, validEquipment.getLastMaintenanceAt());
        
        // Set IN_USE first so the monitor can change it to DOWN_FOR_MAINTENANCE on a fault.
        equipmentDAO.updateStatus(equipmentId, EquipmentStatus.IN_USE);
        
        // Notify maintenance observers and stop only for a diagnostic alert.
        List<MaintenanceAlert> alerts = maintenanceMonitor.checkEquipment(
                equipmentId, hoursSinceService, validEquipment.getMaintenanceThresholdHours(),
                reading.hasFault() ? reading.faultDescription() : null);

        boolean hasDiagnosticFault = alerts.stream()
                .anyMatch(alert -> alert.getReason() == AlertReason.DIAGNOSTIC);
        if (hasDiagnosticFault) {
            throw new ValidationException("Equipment has a fault and is down for maintenance.");
        }
        
        // Save and return the new active session with its generated id.
        UsageSessionDTO session = new UsageSessionDTO();
        session.setEquipmentId(equipmentId);
        session.setUserId(userId);
        session.setCheckInAt(LocalDateTime.now());
        session.setSessionId(usageSessionDAO.insertSession(session));
        return session;
    }
    
    /**
     * Closes an existing usage session. The intended implementation will set
     * its checkout time and call {@link UsageSessionDAO#updateSession(UsageSessionDTO)}.
     * This method currently does nothing.
     *
     * @param userId the id of the user who owns the session
     * @param sessionId the id of the usage session to close
     * @throws ValidationException if validation fails
     */
    public void checkOut(int userId, int sessionId) throws ValidationException {
        // check that the userId exists and that the sessionId exists and belongs to that user
    };
    
    /**
     * Builds a report of equipment status and current usage. It will use an EquipmentStatusLineDTO. It currently returns
     * a temporary empty list without querying either DAO.
     *
     * @return a temporary empty list of equipment status lines
     * @throws ValidationException if validation fails
     */
    public List<EquipmentStatusLineDTO> getStatusReport() throws ValidationException {
        return new ArrayList<>();
    }
    
    /**
     * Finds an active usage session for a user. This method currently returns
     * a new placeholder session without querying the DAO.
     *
     * @param userId the id of the user whose active session to find
     * @return a new placeholder usage session
     * @throws ValidationException if validation fails
     * @throws DaoException if the lookup
     */
    public List<UsageSessionDTO> findActiveSession(int userId) throws ValidationException, DaoException {
        return usageSessionDAO.findActiveSessionByUserId(userId);
    }
    
    
}
