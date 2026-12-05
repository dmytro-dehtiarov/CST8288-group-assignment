package cst8288.group1.ckc.business.user;

import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.user.KitchenTech;
import cst8288.group1.ckc.transferobjects.user.Trainer;
import cst8288.group1.ckc.transferobjects.user.User;
import java.time.LocalDateTime;

/**
 * Simple Factory for creating {@link User} and its role-specific subclasses
 * ({@link Trainer} and {@link KitchenTech}) from a {@link Role}.
 *
 * @author Sam Corbett
 */
public class UserFactory {

    /**
     * Creates a new user instance prior to database persistence.
     *
     * @param role         the user's role
     * @param name         full name of the user
     * @param email        unique email address
     * @param passwordHash stored password hash
     * @return a {@link User}, {@link Trainer}, or {@link KitchenTech} instance
     * @throws IllegalArgumentException if {@code role} is {@code null}
     */
    public User createUser(Role role, String name, String email, String passwordHash) {
        if (role == null) {
            throw new IllegalArgumentException("Role cannot be null");
        }
        return switch (role) {
            case MEMBER -> new User(name, email, passwordHash, Role.MEMBER);
            case TRAINER -> new Trainer(name, email, passwordHash);
            case KITCHEN_TECH -> new KitchenTech(name, email, passwordHash);
        };
    }

    /**
     * Creates a hydrated user instance from persisted database values.
     *
     * @param role         the user's role
     * @param userId       database primary key
     * @param name         full name of the user
     * @param email        unique email address
     * @param passwordHash stored password hash
     * @param createdAt    account creation timestamp
     * @return a hydrated {@link User}, {@link Trainer}, or {@link KitchenTech} instance
     * @throws IllegalArgumentException if {@code role} is {@code null}
     */
    public User createUser(Role role, Integer userId, String name, String email,
                           String passwordHash, LocalDateTime createdAt) {
        User user = createUser(role, name, email, passwordHash);
        user.setUserId(userId);
        user.setCreatedAt(createdAt);
        return user;
    }
}