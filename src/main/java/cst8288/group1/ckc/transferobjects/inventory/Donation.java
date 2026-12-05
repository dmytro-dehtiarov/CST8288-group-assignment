package cst8288.group1.ckc.transferobjects.inventory;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

/**
 * Data Transfer Object representing a member's consumable donation to the co-op.
 * Maps to the {@code donations} table.
 *
 * @author Sam Corbett
 */
public class Donation {

    private Integer donationId;
    private Integer consumableId;
    private Integer userId;
    private BigDecimal quantity;
    private LocalDateTime donatedAt;

    /**
     * Default constructor for {@code Donation}.
     */
    public Donation() {}

    /**
     * Constructs a new {@code Donation} prior to persistence.
     *
     * @param consumableId referenced consumable ID
     * @param userId       donating user's ID
     * @param quantity     quantity donated (positive)
     * @param donatedAt    timestamp of the donation
     */
    public Donation(Integer consumableId, Integer userId, BigDecimal quantity,
                    LocalDateTime donatedAt) {
        this.consumableId = consumableId;
        this.userId = userId;
        this.quantity = quantity;
        this.donatedAt = donatedAt;
    }

    /**
     * Constructs a fully populated {@code Donation} retrieved from persistence.
     *
     * @param donationId   database primary key
     * @param consumableId referenced consumable ID
     * @param userId       donating user's ID
     * @param quantity     quantity donated (positive)
     * @param donatedAt    timestamp of the donation
     */
    public Donation(Integer donationId, Integer consumableId, Integer userId,
                    BigDecimal quantity, LocalDateTime donatedAt) {
        this(consumableId, userId, quantity, donatedAt);
        this.donationId = donationId;
    }

    /**
     * Gets the donation's ID.
     *
     * @return the donation ID, or {@code null} if not yet persisted
     */
    public Integer getDonationId() {
        return donationId;
    }

    /**
     * Sets the donation's ID.
     *
     * @param donationId the donation ID to set
     */
    public void setDonationId(Integer donationId) {
        this.donationId = donationId;
    }

    /**
     * Gets the consumable's ID.
     *
     * @return the referenced consumable ID
     */
    public Integer getConsumableId() {
        return consumableId;
    }

    /**
     * Sets the consumable's ID.
     *
     * @param consumableId the referenced consumable ID to set
     */
    public void setConsumableId(Integer consumableId) {
        this.consumableId = consumableId;
    }

    /**
     * Gets the donating user's ID.
     *
     * @return the ID of the user who made the donation
     */
    public Integer getUserId() {
        return userId;
    }

    /**
     * Sets the donating user's ID.
     *
     * @param userId the donating user's ID to set
     */
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    /**
     * Gets the donated quantity.
     *
     * @return the donated quantity
     */
    public BigDecimal getQuantity() {
        return quantity;
    }

    /**
     * Sets the donated quantity.
     *
     * @param quantity the donated quantity to set
     */
    public void setQuantity(BigDecimal quantity) {
        this.quantity = quantity;
    }

    /**
     * Gets the donation timestamp.
     *
     * @return the timestamp when the donation occurred
     */
    public LocalDateTime getDonatedAt() {
        return donatedAt;
    }

    /**
     * Sets the donation timestamp.
     *
     * @param donatedAt the donation timestamp to set
     */
    public void setDonatedAt(LocalDateTime donatedAt) {
        this.donatedAt = donatedAt;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Donation other)) return false;
        return Objects.equals(donationId, other.donationId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(donationId);
    }

    @Override
    public String toString() {
        return "Donation{"
                + "donationId=" + donationId
                + ", consumableId=" + consumableId
                + ", userId=" + userId
                + ", quantity=" + quantity
                + ", donatedAt=" + donatedAt
                + '}';
    }
}
