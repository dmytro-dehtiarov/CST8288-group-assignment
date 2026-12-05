package cst8288.group1.ckc.transferobjects.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data Transfer Object representing a member's consumption of a shared consumable.
 * Maps to the {@code consumable_usages} table.
 *
 * @author Sam Corbett
 */
public class ConsumableUsage {

    private Integer usageId;
    private Integer consumableId;
    private Integer userId;
    private Integer sessionId;
    private BigDecimal quantity;
    private LocalDateTime usedAt;

    /**
     * Default constructor for {@code ConsumableUsage}.
     */
    public ConsumableUsage() {}

    /**
     * Constructs a new {@code ConsumableUsage} prior to persistence.
     *
     * @param consumableId referenced consumable ID
     * @param userId       consuming user's ID
     * @param sessionId    associated usage session ID, or {@code null} if standalone
     * @param quantity     quantity consumed (positive)
     * @param usedAt       timestamp when the consumable was used
     */
    public ConsumableUsage(Integer consumableId, Integer userId, Integer sessionId,
                           BigDecimal quantity, LocalDateTime usedAt) {
        this.consumableId = consumableId;
        this.userId = userId;
        this.sessionId = sessionId;
        this.quantity = quantity;
        this.usedAt = usedAt;
    }

    /**
     * Constructs a fully populated {@code ConsumableUsage} retrieved from persistence.
     *
     * @param usageId      database primary key
     * @param consumableId referenced consumable ID
     * @param userId       consuming user's ID
     * @param sessionId    associated usage session ID, or {@code null} if standalone
     * @param quantity     quantity consumed (positive)
     * @param usedAt       timestamp when the consumable was used
     */
    public ConsumableUsage(Integer usageId, Integer consumableId, Integer userId, Integer sessionId,
                           BigDecimal quantity, LocalDateTime usedAt) {
        this(consumableId, userId, sessionId, quantity, usedAt);
        this.usageId = usageId;
    }

    /**
     * Gets the usage ID.
     *
     * @return the usage ID, or {@code null} if not yet persisted
     */
    public Integer getUsageId() {
        return usageId;
    }

    /**
     * Sets the usage ID.
     *
     * @param usageId the usage ID to set
     */
    public void setUsageId(Integer usageId) {
        this.usageId = usageId;
    }

    /**
     * Gets the consumable ID.
     *
     * @return the referenced consumable ID
     */
    public Integer getConsumableId() {
        return consumableId;
    }

    /**
     * Sets the consumable ID.
     *
     * @param consumableId the referenced consumable ID to set
     */
    public void setConsumableId(Integer consumableId) {
        this.consumableId = consumableId;
    }

    /**
     * Gets the consuming user's ID.
     *
     * @return the ID of the user who consumed the item
     */
    public Integer getUserId() {
        return userId;
    }

    /**
     * Sets the consuming user's ID.
     *
     * @param userId the consuming user's ID to set
     */
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    /**
     * Gets the associated usage session ID.
     *
     * @return the associated session ID, or {@code null} if none
     */
    public Integer getSessionId() {
        return sessionId;
    }

    /**
     * Sets the associated usage session ID.
     *
     * @param sessionId the associated session ID to set
     */
    public void setSessionId(Integer sessionId) {
        this.sessionId = sessionId;
    }

    /**
     * Gets the consumed quantity.
     *
     * @return the consumed quantity
     */
    public BigDecimal getQuantity() {
        return quantity;
    }

    /**
     * Sets the consumed quantity.
     *
     * @param quantity the consumed quantity to set
     */
    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    /**
     * Gets the usage timestamp.
     *
     * @return the timestamp when the item was used
     */
    public LocalDateTime getUsedAt() {
        return usedAt;
    }

    /**
     * Sets the usage timestamp.
     *
     * @param usedAt the usage timestamp to set
     */
    public void setUsedAt(LocalDateTime usedAt) {
        this.usedAt = usedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ConsumableUsage other)) return false;
        return Objects.equals(usageId, other.usageId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(usageId);
    }

    @Override
    public String toString() {
        return "ConsumableUsage{"
                + "usageId=" + usageId
                + ", consumableId=" + consumableId
                + ", userId=" + userId
                + ", sessionId=" + sessionId
                + ", quantity=" + quantity
                + ", usedAt=" + usedAt
                + '}';
    }
}
