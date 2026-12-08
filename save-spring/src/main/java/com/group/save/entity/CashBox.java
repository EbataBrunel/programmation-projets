package com.group.save.entity;

import com.group.save.enums.CashBoxType;
import com.group.save.enums.CashBoxNature;
import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.math.BigDecimal;
import java.util.UUID;

@Entity
public class CashBox {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID publicId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CashBoxType cashBoxType;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CashBoxNature cashBoxNature;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String comment;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    public CashBox(){}

    public CashBox(CashBoxType cashBoxType, BigDecimal amount, CashBoxNature cashBoxNature, String comment, User user) {
        this.cashBoxType = cashBoxType;
        this.amount = amount;
        this.cashBoxNature = cashBoxNature;
        this.comment = comment;
        this.user = user;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public CashBoxType getCashBoxType() {
        return cashBoxType;
    }

    public void setCashBoxType(CashBoxType cashBoxType) {
        this.cashBoxType = cashBoxType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public CashBoxNature getCashBoxNature() {
        return cashBoxNature;
    }

    public void setCashBoxNature(CashBoxNature cashBoxNature) {
        this.cashBoxNature = cashBoxNature;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    @PrePersist
    protected void onCreate() {
        if (publicId == null) {
            publicId = UUID.randomUUID();
        }

        if( createdAt == null){
            this.createdAt = LocalDateTime.now();
        }
    }
}
