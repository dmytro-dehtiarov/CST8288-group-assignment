package cst8288.group1.ckc.dataaccess.inventory;

import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.dataaccess.DataSource;
import cst8288.group1.ckc.transferobjects.enums.ConsumableUnit;
import cst8288.group1.ckc.transferobjects.inventory.Consumable;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of {@link ConsumableDao} for MySQL.
 *
 * @author Sam Corbett
 */
public class ConsumableDaoImpl implements ConsumableDao {

    private static final String COLUMNS =
            "consumable_id, name, unit, credit_value_per_unit, reorder_level";

    /**
     * Default constructor creates the DAO.
     */
    public ConsumableDaoImpl() {}

    /**
     * {@inheritDoc}
     */
    @Override
    public List<Consumable> findAll() throws DaoException {
        String sql = "SELECT " + COLUMNS + " FROM consumables ORDER BY name, consumable_id";
        List<Consumable> consumables = new ArrayList<>();
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    consumables.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new DaoException("findAll consumables failed", e);
        }
        return consumables;
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Consumable findById(int consumableId) throws DaoException {
        String sql = "SELECT " + COLUMNS + " FROM consumables WHERE consumable_id = ?";
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, consumableId);
                try (ResultSet rs = ps.executeQuery()) {
                    return rs.next() ? mapRow(rs) : null;
                }
            }
        } catch (SQLException e) {
            throw new DaoException("findById consumable failed", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public Consumable add(Consumable consumable) throws DaoException {
        String sql = "INSERT INTO consumables (name, unit, credit_value_per_unit, reorder_level) "
                + "VALUES (?, ?, ?, ?)";
        int consumableId;
        BigDecimal reorderLevel = consumable.getReorderLevel() != null
                ? consumable.getReorderLevel()
                : BigDecimal.ZERO;
        try {
            Connection conn = DataSource.INSTANCE.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, consumable.getName());
                ps.setString(2, consumable.getUnit().name());
                ps.setBigDecimal(3, consumable.getCreditValuePerUnit());
                ps.setBigDecimal(4, reorderLevel);
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new DaoException("Insert failed: no consumable_id was generated");
                    }
                    consumableId = keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DaoException("add consumable failed", e);
        }
        return new Consumable(
                consumableId,
                consumable.getName(),
                consumable.getUnit(),
                consumable.getCreditValuePerUnit(),
                reorderLevel);
    }

    private static Consumable mapRow(ResultSet rs) throws SQLException {
        return new Consumable(
                rs.getInt("consumable_id"),
                rs.getString("name"),
                ConsumableUnit.valueOf(rs.getString("unit")),
                rs.getBigDecimal("credit_value_per_unit"),
                rs.getBigDecimal("reorder_level"));
    }
}
