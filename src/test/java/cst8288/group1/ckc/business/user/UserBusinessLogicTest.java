package cst8288.group1.ckc.business.user;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.dataaccess.user.UserDao;
import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.user.Trainer;
import cst8288.group1.ckc.transferobjects.user.User;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link UserBusinessLogic} registration validation and lookup.
 *
 * @author Sam Corbett
 */
class UserBusinessLogicTest {

    private FakeUserDao fakeDao;
    private UserBusinessLogic logic;

    @BeforeEach
    void setUp() {
        fakeDao = new FakeUserDao();
        logic = new UserBusinessLogic(fakeDao, new UserFactory());
    }

    @Test
    void registerSavesValidUserAndNormalizesEmail() throws Exception {
        User registered = logic.register("Alex Trainer", "Alex@CKC.ca", "hashedPw", Role.TRAINER);

        assertNotNull(registered.getUserId());
        assertTrue(registered instanceof Trainer);
        assertEquals("alex@ckc.ca", registered.getEmail());
        assertNotEquals("hashedPw", registered.getPasswordHash());
        assertTrue(PasswordHasher.verify("hashedPw", registered.getPasswordHash()));
    }

    @Test
    void authenticateReturnsRegisteredUserForCorrectPassword() throws Exception {
        User registered = logic.register("Alex Trainer", "alex@ckc.ca", "password", Role.TRAINER);

        assertSame(registered, logic.authenticate("alex@ckc.ca", "password").orElseThrow());
    }

    @Test
    void authenticateReturnsEmptyForIncorrectPassword() throws Exception {
        logic.register("Alex Trainer", "alex@ckc.ca", "password", Role.TRAINER);

        assertTrue(logic.authenticate("alex@ckc.ca", "wrong-password").isEmpty());
    }

    @Test
    void authenticateReturnsEmptyForUnknownEmail() throws Exception {
        logic.register("Alex Trainer", "alex@ckc.ca", "password", Role.TRAINER);

        assertTrue(logic.authenticate("unknown@ckc.ca", "password").isEmpty());
    }

    @Test
    void authenticateNormalizesEmailCase() throws Exception {
        User registered = logic.register("Alex Trainer", "alex@ckc.ca", "password", Role.TRAINER);

        assertSame(registered, logic.authenticate("ALEX@ckc.ca", "password").orElseThrow());
    }

    @Test
    void registerRejectsBlankName() {
        assertThrows(ValidationException.class,
                () -> logic.register("   ", "sam@ckc.ca", "hashedPw", Role.MEMBER));
        assertTrue(fakeDao.byId.isEmpty());
    }

    @Test
    void registerRejectsMalformedEmail() {
        assertThrows(ValidationException.class,
                () -> logic.register("Sam Corbett", "not-an-email", "hashedPw", Role.MEMBER));
        assertTrue(fakeDao.byId.isEmpty());
    }

    @Test
    void registerRejectsDuplicateEmail() throws Exception {
        logic.register("First User", "dup@ckc.ca", "hashedPw1", Role.MEMBER);

        assertThrows(ValidationException.class,
                () -> logic.register("Second User", "DUP@ckc.ca", "hashedPw2", Role.MEMBER));
        assertEquals(1, fakeDao.byId.size());
    }

    /**
     * In-memory {@link UserDao} stub for testing business logic without a database.
     */
    public final class FakeUserDao implements UserDao {
        private final Map<Integer, User> byId = new HashMap<>();
        private final Map<String, User> byEmail = new HashMap<>();
        private int nextId = 1;

        @Override
        public int add(User user) {
            int id = nextId++;
            user.setUserId(id);
            byId.put(id, user);
            byEmail.put(user.getEmail().toLowerCase(), user);
            return id;
        }

        @Override
        public Optional<User> findById(int userId) {
            return Optional.ofNullable(byId.get(userId));
        }

        @Override
        public Optional<User> findByEmail(String email) {
            return Optional.ofNullable(byEmail.get(email.toLowerCase()));
        }
    }
}