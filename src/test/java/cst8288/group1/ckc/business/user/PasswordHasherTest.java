package cst8288.group1.ckc.business.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Tests password hashing and verification.
 *
 * @author Dmytro Dehtiarov
 */
class PasswordHasherTest {

    private static final String PASSWORD = "password";

    @Test
    void verifyReturnsTrueWhenPasswordIsCorrect() {
        assertTrue(PasswordHasher.verify(PASSWORD, PasswordHasher.hash(PASSWORD)));
    }

    @Test
    void verifyReturnsFalseWhenPasswordIsIncorrect() {
        assertFalse(PasswordHasher.verify("wrong", PasswordHasher.hash(PASSWORD)));
    }

    @Test
    void twoSamePasswordsHashedAreNotTheSame() {
        String h1 = PasswordHasher.hash(PASSWORD);
        String h2 = PasswordHasher.hash(PASSWORD);
        assertNotEquals(h1, h2);
    }

    @Test
    void hashContainsThreeParts() {
        String[] parts = PasswordHasher.hash(PASSWORD).split(":");
        assertEquals(3, parts.length);
    }

    @Test
    void verifyReturnsFalseForInvalidStoredHash() {
        assertFalse(PasswordHasher.verify(PASSWORD, "CHANGE_ME"));
    }

    @Test
    void hashStartsWithConfiguredIterationCount() {
        String[] parts = PasswordHasher.hash(PASSWORD).split(":");

        assertEquals("210000", parts[0]);
    }
}
