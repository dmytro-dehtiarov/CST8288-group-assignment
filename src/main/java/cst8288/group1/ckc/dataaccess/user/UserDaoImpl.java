package cst8288.group1.ckc.dataaccess.user;

import cst8288.group1.ckc.business.user.UserFactory;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.transferobjects.enums.Role;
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
 * Obtains the shared connection from {@link DataSource#INSTANCE} without closing it.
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
     * Default constructor initializing {@link UserFactory}.
     */
    public UserDaoImpl() {
        this(new UserFactory());
    }

    /**
     * Constructs {@code UserDaoImpl} with a provided {@link UserFactory}.
     *
     * @param userFactory factory used to hydrate user entities from rows
     */
    public UserDaoImpl(UserFactory userFactory) {
        this.userFactory = userFactory;
    }

    /**
     * {@inheritDoc}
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
     * {@inheritDoc}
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
     * {@inheritDoc}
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

    private User mapRow(ResultSet rs) throws SQLException {
        int userId = rs.getInt("user_id");
        String name = rs.getString("name");
        String email = rs.getString("email");
        String passwordHash = rs.getString("password_hash");
        Role role = Role.valueOf(rs.getString("role"));
        LocalDateTime createdAt = rs.getObject("created_at", LocalDateTime.class);

        return userFactory.createUser(role, userId, name, email, passwordHash, createdAt);
    }
}