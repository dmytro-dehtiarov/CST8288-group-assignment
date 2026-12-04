package cst8288.group1.ckc.dataaccess.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.dataaccess.DatabaseTest;
import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.user.KitchenTech;
import cst8288.group1.ckc.transferobjects.user.Trainer;
import cst8288.group1.ckc.transferobjects.user.User;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Database tests for {@link UserDaoImpl} against the MySQL test container.
 *
 * <p>{@code DatabaseTest} empties every table before each test, so each test starts with no users
 * and inserts the rows it needs.</p>
 *
 * @author Sam Corbett
 */
class UserDaoImplTest extends DatabaseTest {

    private UserDao dao;

    @BeforeEach
    void createDao() {
        dao = new UserDaoImpl();
    }

    @Test
    void addReturnsTheNewIdAndFindByIdReadsEveryColumn() throws DaoException {
        Trainer trainer = new Trainer("Tara Nguyen", "tara@ckc.test", "hash-1");
        int id = dao.add(trainer);

        Optional<User> found = dao.findById(id);

        assertTrue(id > 0);
        assertTrue(found.isPresent());
        User user = found.get();
        assertEquals(id, user.getUserId());
        assertEquals("Tara Nguyen", user.getName());
        assertEquals("tara@ckc.test", user.getEmail());
        assertEquals("hash-1", user.getPasswordHash());
        assertEquals(Role.TRAINER, user.getRole());
        assertNotNull(user.getCreatedAt());
        assertEquals(
                trainer.getCreatedAt().truncatedTo(ChronoUnit.SECONDS),
                user.getCreatedAt().truncatedTo(ChronoUnit.SECONDS));
    }

    @Test
    void addPersistsExplicitCreatedAt() throws DaoException {
        LocalDateTime createdAt = LocalDateTime.of(2026, 11, 15, 14, 30, 0);
        User user = new User(null, "Alice Martin", "alice@ckc.test", "hash-1", Role.MEMBER, createdAt);

        int id = dao.add(user);
        User found = dao.findById(id).orElseThrow();

        assertEquals(createdAt, found.getCreatedAt());
    }

    @Test
    void addDoesNotChangeTheGivenUser() throws DaoException {
        User user = new User("Alice Martin", "alice@ckc.test", "hash-1", Role.MEMBER);
        LocalDateTime originalCreatedAt = user.getCreatedAt();

        int id = dao.add(user);

        assertTrue(id > 0);
        assertNull(user.getUserId());
        assertEquals(originalCreatedAt, user.getCreatedAt());
    }

    @Test
    void addGivesEachUserADifferentId() throws DaoException {
        int first = dao.add(new User("Alice Martin", "alice@ckc.test", "hash-1", Role.MEMBER));
        int second = dao.add(new User("Bob Leroux", "bob@ckc.test", "hash-2", Role.MEMBER));

        assertTrue(second > first);
    }

    @Test
    void addStoresMemberWhenTheRoleIsNull() throws DaoException {
        User user = new User("Alice Martin", "alice@ckc.test", "hash-1", Role.MEMBER);
        user.setRole(null);

        int id = dao.add(user);

        assertEquals(Role.MEMBER, dao.findById(id).orElseThrow().getRole());
    }

    @Test
    void addThrowsWhenCreatedAtIsNull() {
        User user = new User("Alice Martin", "alice@ckc.test", "hash-1", Role.MEMBER);
        user.setCreatedAt(null);

        assertThrows(DaoException.class, () -> dao.add(user));
    }

    @Test
    void addThrowsWhenTheEmailIsAlreadyUsed() throws DaoException {
        dao.add(new User("Alice Martin", "dup@ckc.test", "hash-1", Role.MEMBER));

        assertThrows(DaoException.class,
                () -> dao.add(new User("Bob Leroux", "dup@ckc.test", "hash-2", Role.MEMBER)));
    }

    @Test
    void addThrowsWhenTheUserIsNull() {
        assertThrows(DaoException.class, () -> dao.add(null));
    }

    @Test
    void findByIdReturnsAPlainUserForAMember() throws DaoException {
        int id = dao.add(new User("Alice Martin", "alice@ckc.test", "hash-1", Role.MEMBER));

        User found = dao.findById(id).orElseThrow();

        assertEquals(User.class, found.getClass());
        assertEquals(Role.MEMBER, found.getRole());
    }

    @Test
    void findByIdReturnsATrainerForATrainer() throws DaoException {
        int id = dao.add(new Trainer("Tara Nguyen", "tara@ckc.test", "hash-1"));

        User found = dao.findById(id).orElseThrow();

        assertInstanceOf(Trainer.class, found);
        assertTrue(found.canScheduleTraining());
    }

    @Test
    void findByIdReturnsAKitchenTechForAKitchenTech() throws DaoException {
        int id = dao.add(new KitchenTech("Ken Okafor", "ken@ckc.test", "hash-1"));

        User found = dao.findById(id).orElseThrow();

        assertInstanceOf(KitchenTech.class, found);
        assertTrue(found.canRegisterEquipment());
    }

    @Test
    void findByIdReadsTheCreatedAtStoredInTheDatabase() throws DaoException, SQLException {
        Connection conn = DataSource.INSTANCE.getConnection();
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("INSERT INTO users (user_id, name, email, password_hash, role, created_at) "
                    + "VALUES (7, 'Ken Okafor', 'ken@ckc.test', 'x', 'KITCHEN_TECH', '2026-11-01 09:00:00')");
        }

        User found = dao.findById(7).orElseThrow();

        assertEquals(7, found.getUserId());
        assertEquals(LocalDateTime.of(2026, 11, 1, 9, 0), found.getCreatedAt());
    }

    @Test
    void findByIdReturnsEmptyForAnUnknownId() throws DaoException {
        dao.add(new User("Alice Martin", "alice@ckc.test", "hash-1", Role.MEMBER));

        assertTrue(dao.findById(99).isEmpty());
    }

    @Test
    void findByEmailReturnsTheMatchingUserWithItsSubtype() throws DaoException {
        dao.add(new User("Alice Martin", "alice@ckc.test", "hash-1", Role.MEMBER));
        int techId = dao.add(new KitchenTech("Ken Okafor", "ken@ckc.test", "hash-2"));

        User found = dao.findByEmail("ken@ckc.test").orElseThrow();

        assertEquals(techId, found.getUserId());
        assertEquals("Ken Okafor", found.getName());
        assertInstanceOf(KitchenTech.class, found);
    }

    @Test
    void findByEmailReturnsEmptyForAnUnknownEmail() throws DaoException {
        dao.add(new User("Alice Martin", "alice@ckc.test", "hash-1", Role.MEMBER));

        assertTrue(dao.findByEmail("nobody@ckc.test").isEmpty());
    }

    @Test
    void findMethodsReturnEmptyWhenThereAreNoUsers() throws DaoException {
        assertTrue(dao.findById(1).isEmpty());
        assertTrue(dao.findByEmail("alice@ckc.test").isEmpty());
    }
}