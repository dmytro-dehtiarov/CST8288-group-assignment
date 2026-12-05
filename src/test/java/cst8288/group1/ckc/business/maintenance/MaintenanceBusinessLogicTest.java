package cst8288.group1.ckc.business.maintenance;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.business.ledger.LedgerBusinessLogic;
import cst8288.group1.ckc.dataaccess.equipment.EquipmentDAO;
import cst8288.group1.ckc.dataaccess.ledger.TransactionDao;
import cst8288.group1.ckc.dataaccess.maintenance.MaintenanceAlertDao;
import cst8288.group1.ckc.dataaccess.maintenance.MaintenanceTaskDao;
import cst8288.group1.ckc.transferobjects.enums.AlertReason;
import cst8288.group1.ckc.transferobjects.enums.EquipmentStatus;
import cst8288.group1.ckc.transferobjects.enums.TransactionSource;
import cst8288.group1.ckc.transferobjects.enums.TransactionType;
import cst8288.group1.ckc.transferobjects.equipment.EquipmentDTO;
import cst8288.group1.ckc.transferobjects.ledger.Transaction;
import cst8288.group1.ckc.transferobjects.maintenance.MaintenanceAlert;
import cst8288.group1.ckc.transferobjects.maintenance.MaintenanceTask;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for the rules of MaintenanceBusinessLogic. Fake DAOs keep the rows in memory and a
 * recording ledger replaces the real one, so no database is used.
 *
 * @author Othman Slassi
 */
class MaintenanceBusinessLogicTest {

    private static final int EQUIPMENT_ID = 4;
    private static final int OTHER_EQUIPMENT_ID = 5;
    private static final int TECH_ID = 10;
    private static final int OTHER_TECH_ID = 11;
    private static final LocalDateTime MONDAY = LocalDateTime.of(2026, 11, 23, 9, 0);
    private static final YearMonth NOVEMBER = YearMonth.of(2026, 11);

    private FakeTaskDao taskDao;
    private FakeAlertDao alertDao;
    private FakeEquipmentDao equipmentDao;
    private RecordingLedger ledger;
    private MaintenanceBusinessLogic logic;

    @BeforeEach
    void setUp() {
        taskDao = new FakeTaskDao();
        alertDao = new FakeAlertDao();
        equipmentDao = new FakeEquipmentDao();
        ledger = new RecordingLedger();
        logic = new MaintenanceBusinessLogic(taskDao, alertDao, equipmentDao, ledger);
    }

    @Test
    void constructorRejectsNullArguments() {
        assertThrows(NullPointerException.class,
                () -> new MaintenanceBusinessLogic(null, alertDao, equipmentDao, ledger));
        assertThrows(NullPointerException.class,
                () -> new MaintenanceBusinessLogic(taskDao, null, equipmentDao, ledger));
        assertThrows(NullPointerException.class,
                () -> new MaintenanceBusinessLogic(taskDao, alertDao, null, ledger));
        assertThrows(NullPointerException.class,
                () -> new MaintenanceBusinessLogic(taskDao, alertDao, equipmentDao, null));
    }

    @Test
    void getOpenAlertsReturnsTheListOfTheDaoAsItIs() throws Exception {
        alertDao.openList = List.of(new MaintenanceAlert(), new MaintenanceAlert());

        assertSame(alertDao.openList, logic.getOpenAlerts());
    }

    @Test
    void getOpenTasksReturnsTheListOfTheDaoAsItIs() throws Exception {
        taskDao.openList = List.of(new MaintenanceTask(), new MaintenanceTask());

        assertSame(taskDao.openList, logic.getOpenTasks());
    }

    @Test
    void scheduleTaskSavesAnOpenUntakenTaskAndReturnsItsId() throws Exception {
        int id = logic.scheduleTask(EQUIPMENT_ID, "Replace conveyor belt", MONDAY, null);

        MaintenanceTask saved = taskDao.tasks.get(id);
        assertEquals(1, taskDao.added.size());
        assertEquals(EQUIPMENT_ID, saved.getEquipmentId());
        assertEquals("Replace conveyor belt", saved.getDescription());
        assertEquals(MONDAY, saved.getScheduledFor());
        assertNull(saved.getTechId());
        assertNull(saved.getCompletedAt());
        assertNull(saved.getMinutesLogged());
        assertTrue(alertDao.links.isEmpty());
    }

    @Test
    void scheduleTaskTrimsTheDescription() throws Exception {
        int id = logic.scheduleTask(EQUIPMENT_ID, "  Replace belt  ", MONDAY, null);

        assertEquals("Replace belt", taskDao.tasks.get(id).getDescription());
    }

    @Test
    void scheduleTaskAccepts255CharactersAfterTrimming() throws Exception {
        String description = "  " + "a".repeat(255) + "  ";

        int id = logic.scheduleTask(EQUIPMENT_ID, description, MONDAY, null);

        assertEquals(255, taskDao.tasks.get(id).getDescription().length());
    }

    @Test
    void scheduleTaskRejectsANullDescription() {
        assertRejected(() -> logic.scheduleTask(EQUIPMENT_ID, null, MONDAY, null));
    }

    @Test
    void scheduleTaskRejectsABlankDescription() {
        assertRejected(() -> logic.scheduleTask(EQUIPMENT_ID, "   ", MONDAY, null));
    }

    @Test
    void scheduleTaskRejectsADescriptionLongerThan255CharactersAfterTrimming() {
        assertRejected(() -> logic.scheduleTask(EQUIPMENT_ID, "a".repeat(256), MONDAY, null));
    }

    @Test
    void scheduleTaskRejectsAMissingScheduledTime() {
        assertRejected(() -> logic.scheduleTask(EQUIPMENT_ID, "Replace belt", null, null));
    }

    @Test
    void scheduleTaskRejectsAnUnknownAlert() {
        assertRejected(() -> logic.scheduleTask(EQUIPMENT_ID, "Replace belt", MONDAY, 99));
    }

    @Test
    void scheduleTaskRejectsAResolvedAlert() {
        MaintenanceAlert alert = alertDao.store(EQUIPMENT_ID, AlertReason.DIAGNOSTIC);
        alert.setResolvedAt(MONDAY);

        assertRejected(() -> logic.scheduleTask(EQUIPMENT_ID, "Replace belt", MONDAY,
                alert.getAlertId()));
    }

    @Test
    void scheduleTaskRejectsAnAlertOfAnotherPieceOfEquipment() {
        MaintenanceAlert alert = alertDao.store(OTHER_EQUIPMENT_ID, AlertReason.DIAGNOSTIC);

        assertRejected(() -> logic.scheduleTask(EQUIPMENT_ID, "Replace belt", MONDAY,
                alert.getAlertId()));
    }

    @Test
    void scheduleTaskRejectsAnAlertAlreadyHandledByATask() {
        MaintenanceAlert alert = alertDao.store(EQUIPMENT_ID, AlertReason.DIAGNOSTIC);
        alert.setTaskId(7);

        ValidationException e = assertThrows(ValidationException.class,
                () -> logic.scheduleTask(EQUIPMENT_ID, "Replace belt", MONDAY,
                        alert.getAlertId()));

        assertEquals("Alert " + alert.getAlertId() + " is already handled by task 7",
                e.getMessage());
        assertTrue(taskDao.added.isEmpty());
        assertTrue(alertDao.links.isEmpty());
        assertEquals(7, alert.getTaskId());
    }

    @Test
    void scheduleTaskLinksTheAlertToTheNewTask() throws Exception {
        MaintenanceAlert alert = alertDao.store(EQUIPMENT_ID, AlertReason.DIAGNOSTIC);

        int id = logic.scheduleTask(EQUIPMENT_ID, "Replace belt", MONDAY, alert.getAlertId());

        assertEquals(1, taskDao.added.size());
        assertEquals(List.of(alert.getAlertId() + "->" + id), alertDao.links);
    }

    @Test
    void takeTaskAssignsAnOpenFreeTaskToTheTech() throws Exception {
        MaintenanceTask task = taskDao.store(null, null);

        logic.takeTask(task.getTaskId(), TECH_ID);

        assertEquals(1, taskDao.updated.size());
        MaintenanceTask saved = taskDao.updated.get(0);
        assertEquals(task.getTaskId(), saved.getTaskId());
        assertEquals(TECH_ID, saved.getTechId());
        assertEquals(EQUIPMENT_ID, saved.getEquipmentId());
        assertEquals("Replace belt", saved.getDescription());
        assertEquals(MONDAY, saved.getScheduledFor());
        assertNull(saved.getCompletedAt());
        assertNull(saved.getMinutesLogged());
    }

    @Test
    void takeTaskAlreadyHeldByTheSameTechChangesNothing() throws Exception {
        MaintenanceTask task = taskDao.store(TECH_ID, null);

        logic.takeTask(task.getTaskId(), TECH_ID);

        assertTrue(taskDao.updated.isEmpty());
        assertEquals(TECH_ID, taskDao.tasks.get(task.getTaskId()).getTechId());
    }

    @Test
    void takeTaskRejectsAnUnknownTask() {
        ValidationException e = assertThrows(ValidationException.class,
                () -> logic.takeTask(99, TECH_ID));

        assertTrue(e.getMessage().contains("does not exist"));
        assertTrue(taskDao.updated.isEmpty());
    }

    @Test
    void takeTaskRejectsACompletedTask() {
        MaintenanceTask task = taskDao.store(null, MONDAY.plusHours(1));

        ValidationException e = assertThrows(ValidationException.class,
                () -> logic.takeTask(task.getTaskId(), TECH_ID));

        assertTrue(e.getMessage().contains("completed"));
        assertTrue(taskDao.updated.isEmpty());
    }

    @Test
    void takeTaskRejectsATaskTakenByAnotherTech() {
        MaintenanceTask task = taskDao.store(OTHER_TECH_ID, null);

        ValidationException e = assertThrows(ValidationException.class,
                () -> logic.takeTask(task.getTaskId(), TECH_ID));

        assertTrue(e.getMessage().contains("another Kitchen-Tech"));
        assertTrue(taskDao.updated.isEmpty());
        assertEquals(OTHER_TECH_ID, taskDao.tasks.get(task.getTaskId()).getTechId());
    }

    @Test
    void completeTaskRejectsZeroMinutes() {
        MaintenanceTask task = taskDao.store(TECH_ID, null);

        assertCompleteRejected(() -> logic.completeTask(task.getTaskId(), TECH_ID, 0),
                "more than 0");
    }

    @Test
    void completeTaskRejectsNegativeMinutes() {
        MaintenanceTask task = taskDao.store(TECH_ID, null);

        assertCompleteRejected(() -> logic.completeTask(task.getTaskId(), TECH_ID, -5),
                "more than 0");
    }

    @Test
    void completeTaskRejectsAnUnknownTask() {
        assertCompleteRejected(() -> logic.completeTask(99, TECH_ID, 30), "does not exist");
    }

    @Test
    void completeTaskRejectsACompletedTask() {
        MaintenanceTask task = taskDao.store(TECH_ID, MONDAY.plusHours(1));

        assertCompleteRejected(() -> logic.completeTask(task.getTaskId(), TECH_ID, 30),
                "already completed");
    }

    @Test
    void completeTaskRejectsATaskNobodyHasTaken() {
        MaintenanceTask task = taskDao.store(null, null);

        assertCompleteRejected(() -> logic.completeTask(task.getTaskId(), TECH_ID, 30),
                "not taken by this Kitchen-Tech");
    }

    @Test
    void completeTaskRejectsATaskTakenByAnotherTech() {
        MaintenanceTask task = taskDao.store(OTHER_TECH_ID, null);

        assertCompleteRejected(() -> logic.completeTask(task.getTaskId(), TECH_ID, 30),
                "not taken by this Kitchen-Tech");
    }

    @Test
    void completeTaskSavesTheTaskWithTheTimeAndMinutes() throws Exception {
        MaintenanceTask task = taskDao.store(TECH_ID, null);
        LocalDateTime before = LocalDateTime.now();

        logic.completeTask(task.getTaskId(), TECH_ID, 90);

        assertEquals(1, taskDao.updated.size());
        MaintenanceTask saved = taskDao.updated.get(0);
        assertEquals(task.getTaskId(), saved.getTaskId());
        assertEquals(TECH_ID, saved.getTechId());
        assertEquals(90, saved.getMinutesLogged());
        assertFalse(saved.getCompletedAt().isBefore(before));
        assertFalse(saved.getCompletedAt().isAfter(LocalDateTime.now()));
    }

    @Test
    void completeTaskResolvesOnlyTheAlertsOfThisTask() throws Exception {
        MaintenanceTask task = taskDao.store(TECH_ID, null);
        MaintenanceAlert mine = alertDao.store(EQUIPMENT_ID, AlertReason.DIAGNOSTIC);
        mine.setTaskId(task.getTaskId());
        MaintenanceAlert otherTask = alertDao.store(EQUIPMENT_ID, AlertReason.WEAR);
        otherTask.setTaskId(task.getTaskId() + 1);
        MaintenanceAlert unlinked = alertDao.store(EQUIPMENT_ID, AlertReason.WEAR);
        MaintenanceAlert otherEquipment = alertDao.store(OTHER_EQUIPMENT_ID,
                AlertReason.DIAGNOSTIC);
        otherEquipment.setTaskId(task.getTaskId());

        logic.completeTask(task.getTaskId(), TECH_ID, 30);

        LocalDateTime completedAt = taskDao.updated.get(0).getCompletedAt();
        assertEquals(List.of(mine.getAlertId()), alertDao.resolved);
        assertEquals(completedAt, mine.getResolvedAt());
        assertNull(otherTask.getResolvedAt());
        assertNull(unlinked.getResolvedAt());
        assertNull(otherEquipment.getResolvedAt());
    }

    @Test
    void completeTaskCreditsTheTechThroughTheLedger() throws Exception {
        MaintenanceTask task = taskDao.store(TECH_ID, null);

        logic.completeTask(task.getTaskId(), TECH_ID, 45);

        assertEquals(1, ledger.recorded.size());
        RecordCall call = ledger.recorded.get(0);
        assertEquals(TECH_ID, call.userId());
        assertEquals(TransactionSource.MAINTENANCE, call.source());
        assertEquals(BigDecimal.valueOf(45), call.units());
        assertNull(call.unitRate());
        assertEquals("Task " + task.getTaskId() + ": Replace belt", call.description());
    }

    @Test
    void completeTaskCutsTheLedgerDescriptionTo255Characters() throws Exception {
        MaintenanceTask task = taskDao.store(TECH_ID, null);
        String description = "a".repeat(255);
        task.setDescription(description);

        logic.completeTask(task.getTaskId(), TECH_ID, 30);

        String recorded = ledger.recorded.get(0).description();
        assertEquals(255, recorded.length());
        assertEquals(("Task " + task.getTaskId() + ": " + description).substring(0, 255), recorded);
    }

    @Test
    void completeTaskMarksTheEquipmentServicedAtTheCompletionTime() throws Exception {
        MaintenanceTask task = taskDao.store(TECH_ID, null);

        logic.completeTask(task.getTaskId(), TECH_ID, 30);

        LocalDateTime completedAt = taskDao.updated.get(0).getCompletedAt();
        assertEquals(List.of(EQUIPMENT_ID + "@" + completedAt), equipmentDao.serviced);
    }

    @Test
    void completeTaskSetsDownEquipmentAvailableWhenNoOpenAlertRemains() throws Exception {
        equipmentDao.statuses.put(EQUIPMENT_ID, EquipmentStatus.DOWN_FOR_MAINTENANCE);
        MaintenanceTask task = taskDao.store(TECH_ID, null);
        MaintenanceAlert mine = alertDao.store(EQUIPMENT_ID, AlertReason.DIAGNOSTIC);
        mine.setTaskId(task.getTaskId());
        alertDao.store(OTHER_EQUIPMENT_ID, AlertReason.DIAGNOSTIC);

        logic.completeTask(task.getTaskId(), TECH_ID, 30);

        assertEquals(List.of(EQUIPMENT_ID + "=" + EquipmentStatus.AVAILABLE),
                equipmentDao.statusUpdates);
    }

    @Test
    void completeTaskSetsDownEquipmentAvailableWhenOnlyAWearAlertRemains() throws Exception {
        equipmentDao.statuses.put(EQUIPMENT_ID, EquipmentStatus.DOWN_FOR_MAINTENANCE);
        MaintenanceTask task = taskDao.store(TECH_ID, null);
        MaintenanceAlert mine = alertDao.store(EQUIPMENT_ID, AlertReason.DIAGNOSTIC);
        mine.setTaskId(task.getTaskId());
        MaintenanceAlert wear = alertDao.store(EQUIPMENT_ID, AlertReason.WEAR);

        logic.completeTask(task.getTaskId(), TECH_ID, 30);

        assertNull(wear.getResolvedAt());
        assertEquals(List.of(EQUIPMENT_ID + "=" + EquipmentStatus.AVAILABLE),
                equipmentDao.statusUpdates);
    }

    @Test
    void completeTaskKeepsDownEquipmentDownWhenAnotherDiagnosticAlertRemains() throws Exception {
        equipmentDao.statuses.put(EQUIPMENT_ID, EquipmentStatus.DOWN_FOR_MAINTENANCE);
        MaintenanceTask task = taskDao.store(TECH_ID, null);
        MaintenanceAlert mine = alertDao.store(EQUIPMENT_ID, AlertReason.WEAR);
        mine.setTaskId(task.getTaskId());
        alertDao.store(EQUIPMENT_ID, AlertReason.DIAGNOSTIC);

        logic.completeTask(task.getTaskId(), TECH_ID, 30);

        assertEquals(1, equipmentDao.serviced.size());
        assertTrue(equipmentDao.statusUpdates.isEmpty());
    }

    @Test
    void completeTaskDoesNotChangeEquipmentThatIsInUse() throws Exception {
        equipmentDao.statuses.put(EQUIPMENT_ID, EquipmentStatus.IN_USE);
        MaintenanceTask task = taskDao.store(TECH_ID, null);

        logic.completeTask(task.getTaskId(), TECH_ID, 30);

        assertEquals(1, equipmentDao.serviced.size());
        assertTrue(equipmentDao.statusUpdates.isEmpty());
    }

    @Test
    void completeTaskDoesNotChangeEquipmentThatIsAvailable() throws Exception {
        equipmentDao.statuses.put(EQUIPMENT_ID, EquipmentStatus.AVAILABLE);
        MaintenanceTask task = taskDao.store(TECH_ID, null);

        logic.completeTask(task.getTaskId(), TECH_ID, 30);

        assertEquals(1, equipmentDao.serviced.size());
        assertTrue(equipmentDao.statusUpdates.isEmpty());
    }

    @Test
    void activityReportSumsCreditsPerSource() throws Exception {
        ledger.statement = List.of(
                credit(TransactionSource.MAINTENANCE, "30.00"),
                credit(TransactionSource.TRAINING, "20.00"),
                credit(TransactionSource.MAINTENANCE, "15.50"),
                credit(TransactionSource.DONATION, "5.00"));

        Map<TransactionSource, BigDecimal> report = logic.getActivityReport(TECH_ID, NOVEMBER);

        assertEquals(List.of(TransactionSource.DONATION, TransactionSource.TRAINING,
                TransactionSource.MAINTENANCE), new ArrayList<>(report.keySet()));
        assertEquals(new BigDecimal("45.50"), report.get(TransactionSource.MAINTENANCE));
        assertEquals(new BigDecimal("20.00"), report.get(TransactionSource.TRAINING));
        assertEquals(new BigDecimal("5.00"), report.get(TransactionSource.DONATION));
        assertEquals(List.of(TECH_ID + "@" + NOVEMBER), ledger.statementRequests);
    }

    @Test
    void activityReportCountsOnlyCredits() throws Exception {
        ledger.statement = List.of(
                credit(TransactionSource.MAINTENANCE, "30.00"),
                new Transaction(TECH_ID, TransactionType.DEBIT, TransactionSource.EQUIPMENT_USE,
                        new BigDecimal("12.00"), "Session 1"),
                new Transaction(TECH_ID, TransactionType.DEBIT, TransactionSource.MAINTENANCE,
                        new BigDecimal("4.00"), "Correction"),
                new Transaction(TECH_ID, TransactionType.PAYMENT, TransactionSource.SETTLEMENT,
                        new BigDecimal("50.00"), "October"));

        Map<TransactionSource, BigDecimal> report = logic.getActivityReport(TECH_ID, NOVEMBER);

        assertEquals(Map.of(TransactionSource.MAINTENANCE, new BigDecimal("30.00")), report);
    }

    @Test
    void activityReportIsEmptyWhenNothingWasEarned() throws Exception {
        ledger.statement = List.of(new Transaction(TECH_ID, TransactionType.DEBIT,
                TransactionSource.CONSUMABLE_USE, new BigDecimal("3.00"), "Usage 1"));

        assertTrue(logic.getActivityReport(TECH_ID, NOVEMBER).isEmpty());
    }

    @Test
    void activityReportIsEmptyWithoutTransactions() throws Exception {
        assertTrue(logic.getActivityReport(TECH_ID, NOVEMBER).isEmpty());
    }

    @Test
    void activityReportRejectsANullMonth() {
        assertThrows(IllegalArgumentException.class, () -> logic.getActivityReport(TECH_ID, null));
        assertTrue(ledger.statementRequests.isEmpty());
    }

    /**
     * Returns a credit for TECH_ID with the given source and amount.
     */
    private static Transaction credit(TransactionSource source, String amount) {
        return new Transaction(TECH_ID, TransactionType.CREDIT, source, new BigDecimal(amount),
                source.name());
    }

    /**
     * Checks that completeTask throws a ValidationException whose message contains the given text
     * and that nothing is saved, credited or changed on the equipment.
     */
    private void assertCompleteRejected(ThrowingCall call, String expectedText) {
        ValidationException e = assertThrows(ValidationException.class, call::run);
        assertTrue(e.getMessage().contains(expectedText), e.getMessage());
        assertTrue(taskDao.updated.isEmpty());
        assertTrue(alertDao.resolved.isEmpty());
        assertTrue(ledger.recorded.isEmpty());
        assertTrue(equipmentDao.serviced.isEmpty());
        assertTrue(equipmentDao.statusUpdates.isEmpty());
    }

    /**
     * Checks that the call throws a ValidationException with a message and saves nothing.
     */
    private void assertRejected(ThrowingCall call) {
        ValidationException e = assertThrows(ValidationException.class, call::run);
        assertTrue(e.getMessage() != null && !e.getMessage().isBlank());
        assertTrue(taskDao.added.isEmpty());
        assertTrue(alertDao.links.isEmpty());
    }

    /**
     * A call that may throw a checked exception.
     */
    @FunctionalInterface
    private interface ThrowingCall {
        void run() throws Exception;
    }

    /**
     * In-memory task DAO that records what is added and updated.
     */
    private static final class FakeTaskDao implements MaintenanceTaskDao {
        private final Map<Integer, MaintenanceTask> tasks = new LinkedHashMap<>();
        private final List<MaintenanceTask> added = new ArrayList<>();
        private final List<MaintenanceTask> updated = new ArrayList<>();
        private List<MaintenanceTask> openList = new ArrayList<>();
        private int nextId = 1;

        /**
         * Stores a task for EQUIPMENT_ID scheduled on MONDAY and returns it.
         */
        MaintenanceTask store(Integer techId, LocalDateTime completedAt) {
            MaintenanceTask task = new MaintenanceTask();
            task.setTaskId(nextId++);
            task.setEquipmentId(EQUIPMENT_ID);
            task.setTechId(techId);
            task.setDescription("Replace belt");
            task.setScheduledFor(MONDAY);
            task.setCompletedAt(completedAt);
            task.setMinutesLogged(completedAt == null ? null : 60);
            tasks.put(task.getTaskId(), task);
            return task;
        }

        @Override
        public MaintenanceTask findById(int taskId) {
            MaintenanceTask stored = tasks.get(taskId);
            if (stored == null) {
                return null;
            }
            // Returns a copy, like a real DAO that reads a new object from each row
            MaintenanceTask copy = new MaintenanceTask();
            copy.setTaskId(stored.getTaskId());
            copy.setEquipmentId(stored.getEquipmentId());
            copy.setTechId(stored.getTechId());
            copy.setDescription(stored.getDescription());
            copy.setScheduledFor(stored.getScheduledFor());
            copy.setCompletedAt(stored.getCompletedAt());
            copy.setMinutesLogged(stored.getMinutesLogged());
            return copy;
        }

        @Override
        public List<MaintenanceTask> findAll() {
            return new ArrayList<>(tasks.values());
        }

        @Override
        public List<MaintenanceTask> findOpen() {
            return openList;
        }

        @Override
        public List<MaintenanceTask> findByTech(int techId) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int add(MaintenanceTask task) {
            int id = nextId++;
            added.add(task);
            tasks.put(id, task);
            return id;
        }

        @Override
        public void update(MaintenanceTask task) {
            updated.add(task);
            tasks.put(task.getTaskId(), task);
        }
    }

    /**
     * In-memory alert DAO that records each link as "alertId->taskId" and each resolved alert id.
     */
    private static final class FakeAlertDao implements MaintenanceAlertDao {
        private final Map<Integer, MaintenanceAlert> alerts = new LinkedHashMap<>();
        private final List<String> links = new ArrayList<>();
        private final List<Integer> resolved = new ArrayList<>();
        private List<MaintenanceAlert> openList = new ArrayList<>();
        private int nextId = 1;

        /**
         * Stores an open alert created on MONDAY and returns it.
         */
        MaintenanceAlert store(int equipmentId, AlertReason reason) {
            MaintenanceAlert alert = new MaintenanceAlert();
            alert.setAlertId(nextId++);
            alert.setEquipmentId(equipmentId);
            alert.setReason(reason);
            alert.setCreatedAt(MONDAY);
            alerts.put(alert.getAlertId(), alert);
            return alert;
        }

        @Override
        public MaintenanceAlert findById(int alertId) {
            return alerts.get(alertId);
        }

        @Override
        public List<MaintenanceAlert> findOpen() {
            return openList;
        }

        @Override
        public List<MaintenanceAlert> findOpenByEquipment(int equipmentId) {
            List<MaintenanceAlert> open = new ArrayList<>();
            for (MaintenanceAlert alert : alerts.values()) {
                if (alert.getEquipmentId() == equipmentId && alert.getResolvedAt() == null) {
                    open.add(alert);
                }
            }
            return open;
        }

        @Override
        public MaintenanceAlert findOpenByEquipmentAndReason(int equipmentId, AlertReason reason) {
            throw new UnsupportedOperationException();
        }

        @Override
        public int add(MaintenanceAlert alert) {
            throw new UnsupportedOperationException();
        }

        @Override
        public void linkTask(int alertId, int taskId) {
            links.add(alertId + "->" + taskId);
            alerts.get(alertId).setTaskId(taskId);
        }

        @Override
        public void resolve(int alertId, LocalDateTime resolvedAt) {
            resolved.add(alertId);
            alerts.get(alertId).setResolvedAt(resolvedAt);
        }
    }

    /**
     * Equipment DAO that records status updates as "equipmentId=status" and service times as
     * "equipmentId@time". getEquipmentById returns equipment with the status put in
     * {@code statuses}, or {@code null} for an id that has none.
     */
    private static final class FakeEquipmentDao implements EquipmentDAO {
        @Override
        public java.util.List<cst8288.group1.ckc.transferobjects.equipment.EquipmentStatusLineDTO> getStatusReport() {
            throw new UnsupportedOperationException("Not used by this test");
        }

        private final Map<Integer, EquipmentStatus> statuses = new LinkedHashMap<>();
        private final List<String> statusUpdates = new ArrayList<>();
        private final List<String> serviced = new ArrayList<>();

        @Override
        public void updateStatus(int equipmentId, EquipmentStatus status) {
            statusUpdates.add(equipmentId + "=" + status);
        }

        @Override
        public void markServiced(int id, LocalDateTime serviceTime) {
            serviced.add(id + "@" + serviceTime);
        }

        @Override
        public int createEquipment(EquipmentDTO equipment) {
            throw new UnsupportedOperationException();
        }

        @Override
        public List<EquipmentDTO> getAllEquipment() {
            throw new UnsupportedOperationException();
        }

        @Override
        public EquipmentDTO getEquipmentById(int equipmentId) {
            EquipmentStatus status = statuses.get(equipmentId);
            if (status == null) {
                return null;
            }
            EquipmentDTO equipment = new EquipmentDTO();
            equipment.setEquipmentId(equipmentId);
            equipment.setStatus(status);
            return equipment;
        }

        @Override
        public EquipmentDTO getEquipmentByAssetTag(String assetTag) {
            throw new UnsupportedOperationException();
        }
    }

    /**
     * Arguments of one call to LedgerBusinessLogic.record.
     */
    private record RecordCall(int userId, TransactionSource source, BigDecimal units,
            BigDecimal unitRate, String description) {
    }

    /**
     * Ledger that records the calls it receives and returns a preset statement, without a
     * TransactionDao.
     */
    private static final class RecordingLedger extends LedgerBusinessLogic {
        private final List<RecordCall> recorded = new ArrayList<>();
        private final List<String> statementRequests = new ArrayList<>();
        private List<Transaction> statement = List.of();

        RecordingLedger() {
            super(new UnusedTransactionDao());
        }

        @Override
        public Transaction record(int userId, TransactionSource source, BigDecimal units,
                BigDecimal unitRate, String description) {
            recorded.add(new RecordCall(userId, source, units, unitRate, description));
            return new Transaction(userId, TransactionType.CREDIT, source, units, description);
        }

        @Override
        public List<Transaction> getStatement(int userId, YearMonth month) {
            statementRequests.add(userId + "@" + month);
            return statement;
        }
    }

    /**
     * Need face TransactionDao, otherwise will throw nullpointer
     */
    private static final class UnusedTransactionDao implements TransactionDao {
        @Override public Transaction add(Transaction t) { throw new UnsupportedOperationException(); }
        @Override public Transaction findById(int id) { throw new UnsupportedOperationException(); }
        @Override public List<Transaction> findByUser(int userId) { throw new UnsupportedOperationException(); }
        @Override public List<Transaction> findByUserAndMonth(int userId, YearMonth month) {
            throw new UnsupportedOperationException();
        }
    }
}
