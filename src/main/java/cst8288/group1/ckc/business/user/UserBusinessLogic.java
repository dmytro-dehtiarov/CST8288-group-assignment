package cst8288.group1.ckc.business.user;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.user.UserDao;
import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.user.User;

import java.sql.PseudoColumnUsage;
import java.util.Optional;
import java.util.regex.Pattern;

/**
 * Business logic component for user registration and account lookup operations.
 * Coordinates validation, object creation via {@link UserFactory}, and persistence
 * via {@link UserDao}.
 *
 * @author Sam Corbett
 */
public class UserBusinessLogic {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private final UserDao userDao;
    private final UserFactory userFactory;

    /**
     * Constructs {@code UserBusinessLogic} with explicit dependencies.
     *
     * @param userDao     data access implementation for users
     * @param userFactory factory for creating user instances
     */
    public UserBusinessLogic(UserDao userDao, UserFactory userFactory) {
        if (userDao == null) {
            throw new IllegalArgumentException("UserDao cannot be null");
        }
        if (userFactory == null) {
            throw new IllegalArgumentException("UserFactory cannot be null");
        }
        this.userDao = userDao;
        this.userFactory = userFactory;
    }

    /**
     * Registers a new user account after validating inputs and checking email uniqueness.
     * Expects {@code passwordHash} to already be hashed prior to calling this method.
     *
     * @param name         full name of the user
     * @param email        unique email address
     * @param passwordHash pre-hashed password
     * @param role         assigned user role
     * @return the newly registered {@link User} with its generated ID set
     * @throws ValidationException if input validation or uniqueness checks fail
     * @throws DaoException        if a database access error occurs
     */
    public User register(String name, String email, String password, Role role)
            throws ValidationException, DaoException {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name is required");
        }
        if (email == null || email.isBlank()) {
            throw new ValidationException("Email is required");
        }

        String normalizedName = name.trim();
        String normalizedEmail = email.trim().toLowerCase();

        if (!EMAIL_PATTERN.matcher(normalizedEmail).matches()) {
            throw new ValidationException("Malformed email address");
        }
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password is required");
        }
        if (role == null) {
            throw new ValidationException("Role is required");
        }
        if (userDao.findByEmail(normalizedEmail).isPresent()) {
            throw new ValidationException("Email is already in use");
        }

        String passwordHash = PasswordHasher.hash(password);
        User user = userFactory.createUser(role, normalizedName, normalizedEmail, passwordHash);
        int generatedId = userDao.add(user);
        user.setUserId(generatedId);
        return user;
    }

    /**
     * Checks an email and a password.
     *
     * @param email    the email
     * @param password the plain password
     * @return the user, or empty when the email is unknown or the password is wrong
     * @throws DaoException if reading fails
     */
    public Optional<User> authenticate(String email, String password) throws DaoException {
        if (email == null || email.isBlank() || password == null) {
            return Optional.empty();
        }
        return userDao.findByEmail(email.trim().toLowerCase())
                .filter(user -> PasswordHasher.verify(password, user.getPasswordHash()));
    }

    /**
     * Retrieves a user by ID.
     *
     * @param userId the user ID to look up
     * @return an {@link Optional} containing the matching {@link User}, or empty if not found
     * @throws ValidationException if {@code userId} is not positive
     * @throws DaoException        if a database error occurs
     */
    public Optional<User> findById(int userId) throws ValidationException, DaoException {
        if (userId <= 0) {
            throw new ValidationException("User ID must be positive");
        }
        return userDao.findById(userId);
    }

    /**
     * Retrieves a user by email address.
     *
     * @param email the email address to look up
     * @return an {@link Optional} containing the matching {@link User}, or empty if not found
     * @throws ValidationException if {@code email} is null or blank
     * @throws DaoException        if a database error occurs
     */
    public Optional<User> findByEmail(String email) throws ValidationException, DaoException {
        if (email == null || email.isBlank()) {
            throw new ValidationException("Email is required");
        }
        return userDao.findByEmail(email.trim().toLowerCase());
    }
}