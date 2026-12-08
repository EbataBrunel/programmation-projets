package com.group.save.entity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "deposit_history",
        indexes = {
                @Index(name = "idx_deposit_history_deposit",
                        columnList = "deposit_id"),
                @Index(name = "idx_deposit_history_date",
                        columnList = "changed_at")
        }
)
public class DepositHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "deposit_id", nullable = false)
    private Long depositId;

    @Column(name = "deposit_public_id", nullable = false)
    private UUID depositPublicId;

    @Column(nullable = false, length = 20)
    private String operation;

    @Column(name = "amount_before", precision = 19, scale = 2)
    private BigDecimal amountBefore;

    @Column(name = "amount_after", precision = 19, scale = 2)
    private BigDecimal amountAfter;

    @Column(name = "card_id_before")
    private Long cardIdBefore;

    @Column(name = "card_id_after")
    private Long cardIdAfter;

    @Column(name = "owner_user_id_before")
    private Long ownerUserIdBefore;

    @Column(name = "owner_user_id_after")
    private Long ownerUserIdAfter;

    @Column(name = "changed_by_user_id")
    private Long changedByUserId;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    public DepositHistory() {}

    public Long getId() {
        return id;
    }

    public Long getDepositId() {
        return depositId;
    }

    public UUID getDepositPublicId() {
        return depositPublicId;
    }

    public String getOperation() {
        return operation;
    }

    public BigDecimal getAmountBefore() {
        return amountBefore;
    }

    public BigDecimal getAmountAfter() {
        return amountAfter;
    }

    public Long getCardIdBefore() {
        return cardIdBefore;
    }

    public Long getCardIdAfter() {
        return cardIdAfter;
    }

    public Long getOwnerUserIdBefore() {
        return ownerUserIdBefore;
    }

    public Long getOwnerUserIdAfter() {
        return ownerUserIdAfter;
    }

    public Long getChangedByUserId() {
        return changedByUserId;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setDepositId(Long depositId) {
        this.depositId = depositId;
    }

    public void setDepositPublicId(UUID depositPublicId) {
        this.depositPublicId = depositPublicId;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public void setAmountBefore(BigDecimal amountBefore) {
        this.amountBefore = amountBefore;
    }

    public void setAmountAfter(BigDecimal amountAfter) {
        this.amountAfter = amountAfter;
    }

    public void setCardIdBefore(Long cardIdBefore) {
        this.cardIdBefore = cardIdBefore;
    }

    public void setCardIdAfter(Long cardIdAfter) {
        this.cardIdAfter = cardIdAfter;
    }

    public void setOwnerUserIdBefore(Long ownerUserIdBefore) {
        this.ownerUserIdBefore = ownerUserIdBefore;
    }

    public void setOwnerUserIdAfter(Long ownerUserIdAfter) {
        this.ownerUserIdAfter = ownerUserIdAfter;
    }

    public void setChangedByUserId(Long changedByUserId) {
        this.changedByUserId = changedByUserId;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }

    @PrePersist
    protected void onCreate() {
        if (changedAt == null) {
            changedAt = LocalDateTime.now();
        }
    }
}
