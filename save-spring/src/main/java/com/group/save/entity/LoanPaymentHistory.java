package com.group.save.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_payment_history")
public class LoanPaymentHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private UUID loanPaymentPublicId;

    @Column(nullable = false, length = 20)
    private String operation; // CREATE, UPDATE, DELETE

    private Long loanRequestIdBefore;
    private Long loanRequestIdAfter;

    @Column(precision = 15, scale = 2)
    private BigDecimal amountBefore;

    @Column(precision = 15, scale = 2)
    private BigDecimal amountAfter;

    @Column(length = 7)
    private String monthBefore;

    @Column(length = 7)
    private String monthAfter;

    @Column(columnDefinition = "TEXT")
    private String commentBefore;

    @Column(columnDefinition = "TEXT")
    private String commentAfter;

    private LocalDate paymentDateBefore;
    private LocalDate paymentDateAfter;

    private Long adminIdBefore;
    private Long adminIdAfter;

    // Utilisateur qui a réalisé l'opération d'audit
    private Long changedByAdminId;

    @Column(nullable = false)
    private LocalDateTime changedAt;

    public LoanPaymentHistory() {
    }

    @PrePersist
    protected void onCreate() {
        if (changedAt == null) {
            changedAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public UUID getLoanPaymentPublicId() { return loanPaymentPublicId; }
    public void setLoanPaymentPublicId(UUID id) {
        this.loanPaymentPublicId = id;
    }

    public String getOperation() { return operation; }
    public void setOperation(String operation) {
        this.operation = operation;
    }

    public Long getLoanRequestIdBefore() { return loanRequestIdBefore; }
    public void setLoanRequestIdBefore(Long id) {
        this.loanRequestIdBefore = id;
    }

    public Long getLoanRequestIdAfter() { return loanRequestIdAfter; }
    public void setLoanRequestIdAfter(Long id) {
        this.loanRequestIdAfter = id;
    }

    public BigDecimal getAmountBefore() { return amountBefore; }
    public void setAmountBefore(BigDecimal amount) {
        this.amountBefore = amount;
    }

    public BigDecimal getAmountAfter() { return amountAfter; }
    public void setAmountAfter(BigDecimal amount) {
        this.amountAfter = amount;
    }

    public String getMonthBefore() { return monthBefore; }
    public void setMonthBefore(String month) {
        this.monthBefore = month;
    }

    public String getMonthAfter() { return monthAfter; }
    public void setMonthAfter(String month) {
        this.monthAfter = month;
    }

    public String getCommentBefore() { return commentBefore; }
    public void setCommentBefore(String comment) {
        this.commentBefore = comment;
    }

    public String getCommentAfter() { return commentAfter; }
    public void setCommentAfter(String comment) {
        this.commentAfter = comment;
    }

    public LocalDate getPaymentDateBefore() { return paymentDateBefore; }
    public void setPaymentDateBefore(LocalDate date) {
        this.paymentDateBefore = date;
    }

    public LocalDate getPaymentDateAfter() { return paymentDateAfter; }
    public void setPaymentDateAfter(LocalDate date) {
        this.paymentDateAfter = date;
    }

    public Long getAdminIdBefore() { return adminIdBefore; }
    public void setAdminIdBefore(Long id) { this.adminIdBefore = id; }

    public Long getAdminIdAfter() { return adminIdAfter; }
    public void setAdminIdAfter(Long id) { this.adminIdAfter = id; }

    public Long getChangedByAdminId() { return changedByAdminId; }
    public void setChangedByAdminId(Long id) {
        this.changedByAdminId = id;
    }

    public LocalDateTime getChangedAt() { return changedAt; }
    public void setChangedAt(LocalDateTime date) {
        this.changedAt = date;
    }
}