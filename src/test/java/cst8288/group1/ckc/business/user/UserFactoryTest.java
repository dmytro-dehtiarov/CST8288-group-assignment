package cst8288.group1.ckc.business.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.user.KitchenTech;
import cst8288.group1.ckc.transferobjects.user.Trainer;
import cst8288.group1.ckc.transferobjects.user.User;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Unit tests for {@link UserFactory} covering every {@link Role}.
 *
 * @author Sam Corbett
 */
class UserFactoryTest {

    private UserFactory factory;

    @BeforeEach
    void setUp() {
        factory = new UserFactory();
    }

    @Test
    void createUserReturnsMemberUserForMemberRole() {
        User created = factory.createUser(Role.MEMBER, "Sam Member", "member@ckc.ca", "hash123");

        assertNotNull(created);
        assertEquals(User.class, created.getClass());
        assertEquals("Sam Member", created.getName());
        assertEquals("member@ckc.ca", created.getEmail());
        assertEquals("hash123", created.getPasswordHash());
        assertEquals(Role.MEMBER, created.getRole());
    }

    @Test
    void createUserReturnsTrainerForTrainerRole() {
        User created = factory.createUser(Role.TRAINER, "Sam Trainer", "trainer@ckc.ca", "hash456");

        assertNotNull(created);
        assertTrue(created instanceof Trainer);
        Trainer trainer = (Trainer) created;
        assertTrue(trainer.canScheduleTraining());
        assertEquals(Role.TRAINER, trainer.getRole());
    }

    @Test
    void createUserReturnsKitchenTechForKitchenTechRole() {
        User created = factory.createUser(Role.KITCHEN_TECH, "Sam Tech", "tech@ckc.ca", "hash789");

        assertNotNull(created);
        assertTrue(created instanceof KitchenTech);
        KitchenTech tech = (KitchenTech) created;
        assertTrue(tech.canRegisterEquipment());
        assertEquals(Role.KITCHEN_TECH, tech.getRole());
    }

    @Test
    void createUserSetsIdAndCreatedAtWhenHydrated() {
        LocalDateTime createdAt = LocalDateTime.of(2026, 12, 3, 15, 0);

        User created = factory.createUser(
                Role.TRAINER, 42, "Sam Trainer", "trainer@ckc.ca", "hash456", createdAt);

        assertEquals(42, created.getUserId());
        assertEquals(createdAt, created.getCreatedAt());
    }

    @Test
    void createUserRejectsNullRole() {
        assertThrows(IllegalArgumentException.class,
                () -> factory.createUser(null, "Sam", "sam@ckc.ca", "hash"));
    }
}