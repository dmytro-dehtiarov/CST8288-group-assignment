package cst8288.group1.ckc.dataaccess.user;

import cst8288.group1.ckc.business.user.UserFactory;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.transferobjects.enums.Role;
import cst8288.group1.ckc.transferobjects.user.KitchenTech;
import cst8288.group1.ckc.transferobjects.user.Trainer;
import cst8288.group1.ckc.transferobjects.user.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.Optional;

/**
 * JDBC implementation of {@link UserDao} for the {@code users} table.
 *
 * <p>Every method obtains the shared connection from {@link DataSource#INSTANCE} and must not close
 * it; only its own {@link PreparedStatement} and {@link ResultSet} are closed. Rows are hydrated
 * into the appropriate {@link User} subtype ({@code User}, {@code Trainer}, or {@code KitchenTech})
 * via {@link UserFactory}. Every {@link SQLException} is wrapped in a {@link DaoException}.</p>
 *
 * @author Sam Corbett
 */
public class UserDaoImpl implements UserDao {

    private static final String COLUMNS = "user_id, name, email, password_hash, role, created_at";
    private static final String INSERT_SQL =
            "INSERT INTO users (name, email, password_hash, role) VALUES (?, ?, ?, ?)";
    private static final String SELECT_BY_ID_SQL =
            "SELECT " + COLUMNS + " FROM users WHERE user_id = ?";
    private static final String SELECT_BY_EMAIL_SQL =
            "SELECT " + COLUMNS + " FROM users WHERE email = ?";

    private final UserFactory userFactory;

    /**
     * Creates the DAO using a default {@link UserFactory} instance.
     *
     * @author Sam Corbett
     */
    public UserDaoImpl() {
        this(new UserFactory());
    }

    /**
     * Creates the DAO with a provided {@link UserFactory} for hydrating user entities.
     *
     * @param userFactory factory used to instantiate the appropriate {@link User} subtype from rows
     * @author Sam Corbett
     */
    public UserDaoImpl(UserFactory userFactory) {
        this.userFactory = userFactory;
    }

    /**
     * Inserts a new user into the {@code users} table.
     *
     * <p>Writes {@code name}, {@code email}, {@code password_hash}, and {@code role} (defaulting to
     * {@link Role#MEMBER} if {@code null}) and reads the generated {@code user_id} using
     * {@link Statement#RETURN_GENERATED_KEYS}. The passed {@link User} object is not modified.</p>
     *
     * @param user the user entity to persist
     * @return the newly generated {@code user_id}
     * @throws DaoException if {@code user} is {@code null}, the insert fails, or no ID is generated
     * @author Sam Corbett
     */
    @Override
    public int add(User user) throws DaoException {
        if (user == null) {
            throw new DaoException("User cannot be null");
        }
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, user.getName());
                ps.setString(2, user.getEmail());
                ps.setString(3, user.getPasswordHash());
                ps.setString(4, (user.getRole() != null ? user.getRole() : Role.MEMBER).name());

                int affectedRows = ps.executeUpdate();
                if (affectedRows == 0) {
                    throw new DaoException("add failed: no rows affected");
                }

                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        return keys.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("add failed for email: " + user.getEmail(), e);
        }
        throw new DaoException("add failed: no user_id was generated");
    }

    /**
     * Finds a single user by their primary key ID.
     *
     * <p>Executes {@code SELECT ... FROM users WHERE user_id = ?} and maps the matching row to the
     * corresponding {@link User} subtype if present.</p>
     *
     * @param userId the {@code user_id} to look up
     * @return an {@link Optional} containing the matching {@link User}, or {@link Optional#empty()}
     *         if no user exists with that ID
     * @throws DaoException if the database query fails
     * @author Sam Corbett
     */
    @Override
    public Optional<User> findById(int userId) throws DaoException {
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_ID_SQL)) {
                ps.setInt(1, userId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new DaoException("findById failed for id: " + userId, e);
        }
    }

    /**
     * Finds a single user by their unique email address.
     *
     * <p>Executes {@code SELECT ... FROM users WHERE email = ?} and maps the matching row to the
     * corresponding {@link User} subtype if present.</p>
     *
     * @param email the email address to search for
     * @return an {@link Optional} containing the matching {@link User}, or {@link Optional#empty()}
     *         if no user exists with that email
     * @throws DaoException if the database query fails
     * @author Sam Corbett
     */
    @Override
    public Optional<User> findByEmail(String email) throws DaoException {
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(SELECT_BY_EMAIL_SQL)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? Optional.of(mapRow(rs)) : Optional.empty();
                }
            }
        } catch (SQLException e) {
            throw new DaoException("findByEmail failed for email: " + email, e);
        }
    }

    /**
     * Maps the current row of a {@link ResultSet} to a hydrated {@link User} instance.
     *
     * @param rs a result set positioned on a row containing all columns in {@link #COLUMNS}
     * @return the hydrated {@link User}, {@code Trainer}, or {@code KitchenTech} for that row
     * @throws SQLException if any column cannot be read from the result set
     */
    private User mapRow(ResultSet rs) throws SQLException {
        Integer userId = rs.getInt("user_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String passwordHash = rs.getString("password_hash");
        Role role = Role.valueOf(rs.getString("role"));
        LocalDateTime createdAt = rs.getObject("created_at", LocalDateTime.class);

        User user = switch (role) {
            case TRAINER -> new Trainer(userId, name, email, passwordHash, createdAt);
            case KITCHEN_TECH -> new KitchenTech(userId, name, email, passwordHash, createdAt);
            case MEMBER -> new User(userId, name, email, passwordHash, role, createdAt);
        };
        user.setUserId(userId);
        user.setCreatedAt(createdAt);
        return user;
    }
}