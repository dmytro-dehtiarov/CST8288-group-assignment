package cst8288.group1.ckc.transferobjects.inventory;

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
    private long quantity;
    private LocalDateTime donatedAt;

    /**
     * Default constructor for {@code Donation}.
     */
    public Donation() {
    }

    /**
     * Constructs a new {@code Donation} prior to persistence.
     *
     * @param consumableId referenced consumable ID
     * @param userId       donating user's ID
     * @param quantity     quantity donated (positive)
     * @param donatedAt    timestamp of the donation
     */
    public Donation(Integer consumableId, Integer userId, long quantity, LocalDateTime donatedAt) {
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
                    long quantity, LocalDateTime donatedAt) {
        this(consumableId, userId, quantity, donatedAt);
        this.donationId = donationId;
    }

    /** 
     * This gets the donation's ID
     * @return the donation ID, or {@code null} if not yet persisted 
     */
    public Integer getDonationId() {
        return donationId;
    }

    /**
     * This sets the donation's ID
     * @param donationId the donation ID to set 
     */
    public void setDonationId(Integer donationId) {
        this.donationId = donationId;
    }

    /** 
     * This gets the consumable's ID
     * @return the referenced consumable ID 
     */
    public Integer getConsumableId() {
        return consumableId;
    }

    /**
     * This sets the consumable's ID
     * @param consumableId the referenced consumable ID to set 
     */
    public void setConsumableId(Integer consumableId) {
        this.consumableId = consumableId;
    }

    /** 
     * This gets the user's ID of a donation
     * @return the ID of the user who made the donation 
     */
    public Integer getUserId() {
        return userId;
    }

    /** 
     * This sets the user's ID
     * @param userId the donating user's ID to set 
     */
    public void setUserId(Integer userId) {
        this.userId = userId;
    }

    /** 
     * This gets the donated quantity
     * @return the donated quantity 
     */
    public long getQuantity() {
        return quantity;
    }

    /** 
     * This sets the donated quantity
     * @param quantity the donated quantity to set 
     */
    public void setQuantity(long quantity) {
        this.quantity = quantity;
    }

    /** 
     * This gets the donation timestamp
     * @return the timestamp when the donation occurred 
     */
    public LocalDateTime getDonatedAt() {
        return donatedAt;
    }

    /** 
     * This sets the donation timestamp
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
