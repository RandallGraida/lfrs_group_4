package org.example.lfrs_group_4_oop.feature.claims.api.domain;

import org.example.lfrs_group_4_oop.shared.primitives.BaseEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

/**
 * Links an Item to a Claimant.
 */
@Entity
@Table(name = "claims")
public class Claim extends BaseEntity {
    @Column(name = "item_id")
    private Integer itemId;

    @Column(name = "claimant_id")
    private Integer claimantId;

    @Column(name = "claim_date")
    private LocalDateTime claimDate;

    public Claim() {
    }

    public Claim(Integer id, Integer itemId, Integer claimantId, LocalDateTime claimDate) {
        this.id = id;
        this.itemId = itemId;
        this.claimantId = claimantId;
        this.claimDate = claimDate;
    }

    public Integer getItemId() {
        return itemId;
    }

    public void setItemId(Integer itemId) {
        this.itemId = itemId;
    }

    public Integer getClaimantId() {
        return claimantId;
    }

    public void setClaimantId(Integer claimantId) {
        this.claimantId = claimantId;
    }

    public LocalDateTime getClaimDate() {
        return claimDate;
    }

    public void setClaimDate(LocalDateTime claimDate) {
        this.claimDate = claimDate;
    }

    @Override
    public String toString() {
        return "Claim{" +
                "id=" + id +
                ", itemId=" + itemId +
                ", claimantId=" + claimantId +
                ", claimDate=" + claimDate +
                '}';
    }
}
