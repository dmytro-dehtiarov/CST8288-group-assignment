package cst8288.group1.ckc.dataaccess.inventory;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.transferobjects.inventory.Donation;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link DonationDao} for MySQL.
 *
 * @author Sam Corbett
 */
public class DonationDaoImpl implements DonationDao {

    private static final String COLUMNS =
            "donation_id, consumable_id, user_id, quantity, donated_at";

    /**
     * Default constructor creates the DAO.
     */
    public DonationDaoImpl() {}

    /**
     * {@inheritDoc}
     */
    @Override
    public Donation add(Donation donation) throws DaoException {
        String sql = "INSERT INTO donations (consumable_id, user_id, quantity, donated_at) "
                + "VALUES (?, ?, ?, ?)";
        LocalDateTime donatedAt = donation.getDonatedAt() != null
                ? donation.getDonatedAt()
                : LocalDateTime.now();
        int donationId;
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setInt(1, donation.getConsumableId());
                ps.setInt(2, donation.getUserId());
                ps.setBigDecimal(3, donation.getQuantity());
                ps.setObject(4, donatedAt);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new DaoException("Insert failed: no donation_id was generated");
                    }
                    donationId = keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("add donation failed", e);
        }
        return new Donation(
                donationId,
                donation.getConsumableId(),
                donation.getUserId(),
                donation.getQuantity(),
                donatedAt);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Donation> findByConsumable(int consumableId) throws DaoException {
        String sql = "SELECT " + COLUMNS + " FROM donations "
                + "WHERE consumable_id = ? ORDER BY donated_at, donation_id";
        List<Donation> donations = new ArrayList<>();
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, consumableId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        donations.add(mapRow(rs));
                    }
                }
            }
        } catch (SQLException e) {
            throw new DaoException("findByConsumable failed", e);
        }
        return donations;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public BigDecimal getTotalDonated(int consumableId) throws DaoException {
        String sql = "SELECT COALESCE(SUM(quantity), 0) FROM donations WHERE consumable_id = ?";
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, consumableId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        BigDecimal total = rs.getBigDecimal(1);
                        return total != null ? total : BigDecimal.ZERO;
                    }
                    return BigDecimal.ZERO;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("getTotalDonated failed", e);
        }
    }

    private static Donation mapRow(ResultSet rs) throws SQLException {
        return new Donation(
                rs.getInt("donation_id"),
                rs.getInt("consumable_id"),
                rs.getInt("user_id"),
                rs.getBigDecimal("quantity"),
                rs.getObject("donated_at", LocalDateTime.class));
    }
}
