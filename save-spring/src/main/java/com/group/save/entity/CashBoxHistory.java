
package com.group.save.entity;

import com.group.save.enums.CashBoxNature;
import com.group.save.enums.CashBoxType;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "cash_box_history",
        indexes = {
                @Index(
                        name = "idx_cash_box_history_public_id",
                        columnList = "cash_box_public_id"
                ),
                @Index(
                        name = "idx_cash_box_history_date",
                        columnList = "changed_at"
                )
        }
)
public class CashBoxHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "cash_box_id")
    private Long cashBoxId;

    @Column(name = "cash_box_public_id", nullable = false)
    private UUID cashBoxPublicId;

    @Column(nullable = false, length = 20)
    private String operation;

    @Enumerated(EnumType.STRING)
    @Column(name = "cash_box_type_before")
    private CashBoxType cashBoxTypeBefore;

    @Enumerated(EnumType.STRING)
    @Column(name = "cash_box_type_after")
    private CashBoxType cashBoxTypeAfter;

    @Column(name = "amount_before", precision = 19, scale = 2)
    private BigDecimal amountBefore;

    @Column(name = "amount_after", precision = 19, scale = 2)
    private BigDecimal amountAfter;

    @Enumerated(EnumType.STRING)
    @Column(name = "cash_box_nature_before")
    private CashBoxNature cashBoxNatureBefore;

    @Enumerated(EnumType.STRING)
    @Column(name = "cash_box_nature_after")
    private CashBoxNature cashBoxNatureAfter;

    @Column(name = "comment_before", columnDefinition = "TEXT")
    private String commentBefore;

    @Column(name = "comment_after", columnDefinition = "TEXT")
    private String commentAfter;

    @Column(name = "user_id_before")
    private Long userIdBefore;

    @Column(name = "user_id_after")
    private Long userIdAfter;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    public CashBoxHistory() {}

    @PrePersist
    protected void onCreate() {
        if (changedAt == null) {
            changedAt = LocalDateTime.now();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCashBoxId() {
        return cashBoxId;
    }

    public void setCashBoxId(Long cashBoxId) {
        this.cashBoxId = cashBoxId;
    }

    public UUID getCashBoxPublicId() {
        return cashBoxPublicId;
    }

    public void setCashBoxPublicId(UUID cashBoxPublicId) {
        this.cashBoxPublicId = cashBoxPublicId;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public CashBoxType getCashBoxTypeBefore() {
        return cashBoxTypeBefore;
    }

    public void setCashBoxTypeBefore(CashBoxType cashBoxTypeBefore) {
        this.cashBoxTypeBefore = cashBoxTypeBefore;
    }

    public CashBoxType getCashBoxTypeAfter() {
        return cashBoxTypeAfter;
    }

    public void setCashBoxTypeAfter(CashBoxType cashBoxTypeAfter) {
        this.cashBoxTypeAfter = cashBoxTypeAfter;
    }

    public BigDecimal getAmountBefore() {
        return amountBefore;
    }

    public void setAmountBefore(BigDecimal amountBefore) {
        this.amountBefore = amountBefore;
    }

    public BigDecimal getAmountAfter() {
        return amountAfter;
    }

    public void setAmountAfter(BigDecimal amountAfter) {
        this.amountAfter = amountAfter;
    }

    public CashBoxNature getCashBoxNatureBefore() {
        return cashBoxNatureBefore;
    }

    public void setCashBoxNatureBefore(CashBoxNature cashBoxNatureBefore) {
        this.cashBoxNatureBefore = cashBoxNatureBefore;
    }

    public CashBoxNature getCashBoxNatureAfter() {
        return cashBoxNatureAfter;
    }

    public void setCashBoxNatureAfter(CashBoxNature cashBoxNatureAfter) {
        this.cashBoxNatureAfter = cashBoxNatureAfter;
    }

    public String getCommentBefore() {
        return commentBefore;
    }

    public void setCommentBefore(String commentBefore) {
        this.commentBefore = commentBefore;
    }

    public String getCommentAfter() {
        return commentAfter;
    }

    public void setCommentAfter(String commentAfter) {
        this.commentAfter = commentAfter;
    }

    public Long getUserIdBefore() {
        return userIdBefore;
    }

    public void setUserIdBefore(Long userIdBefore) {
        this.userIdBefore = userIdBefore;
    }

    public Long getUserIdAfter() {
        return userIdAfter;
    }

    public void setUserIdAfter(Long userIdAfter) {
        this.userIdAfter = userIdAfter;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
