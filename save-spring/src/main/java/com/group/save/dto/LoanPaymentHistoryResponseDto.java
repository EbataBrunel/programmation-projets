package com.group.save.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class LoanPaymentHistoryResponseDto {

    private Long id;
    private UUID loanPaymentPublicId;
    private String operation;
    private Long loanRequestIdBefore;
    private Long loanRequestIdAfter;
    private BigDecimal amountBefore;
    private BigDecimal amountAfter;
    private String monthBefore;
    private String monthAfter;
    private String commentBefore;
    private String commentAfter;
    private LocalDate paymentDateBefore;
    private LocalDate paymentDateAfter;
    private Long adminIdBefore;
    private Long adminIdAfter;
    private Long changedByAdminId;
    private String changedByAdminName;
    private LocalDateTime changedAt;

    public LoanPaymentHistoryResponseDto(Long id, UUID loanPaymentPublicId, String operation, Long loanRequestIdBefore, Long loanRequestIdAfter, BigDecimal amountBefore, BigDecimal amountAfter, String monthBefore, String monthAfter, String commentBefore, String commentAfter, LocalDate paymentDateBefore, LocalDate paymentDateAfter, Long adminIdBefore, Long adminIdAfter, Long changedByAdminId, String changedByAdminName, LocalDateTime changedAt) {
        this.id = id;
        this.loanPaymentPublicId = loanPaymentPublicId;
        this.operation = operation;
        this.loanRequestIdBefore = loanRequestIdBefore;
        this.loanRequestIdAfter = loanRequestIdAfter;
        this.amountBefore = amountBefore;
        this.amountAfter = amountAfter;
        this.monthBefore = monthBefore;
        this.monthAfter = monthAfter;
        this.commentBefore = commentBefore;
        this.commentAfter = commentAfter;
        this.paymentDateBefore = paymentDateBefore;
        this.paymentDateAfter = paymentDateAfter;
        this.adminIdBefore = adminIdBefore;
        this.adminIdAfter = adminIdAfter;
        this.changedByAdminId = changedByAdminId;
        this.changedByAdminName = changedByAdminName;
        this.changedAt = changedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getLoanPaymentPublicId() {
        return loanPaymentPublicId;
    }

    public void setLoanPaymentPublicId(UUID loanPaymentPublicId) {
        this.loanPaymentPublicId = loanPaymentPublicId;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public Long getLoanRequestIdBefore() {
        return loanRequestIdBefore;
    }

    public void setLoanRequestIdBefore(Long loanRequestIdBefore) {
        this.loanRequestIdBefore = loanRequestIdBefore;
    }

    public Long getLoanRequestIdAfter() {
        return loanRequestIdAfter;
    }

    public void setLoanRequestIdAfter(Long loanRequestIdAfter) {
        this.loanRequestIdAfter = loanRequestIdAfter;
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

    public String getMonthBefore() {
        return monthBefore;
    }

    public void setMonthBefore(String monthBefore) {
        this.monthBefore = monthBefore;
    }

    public String getMonthAfter() {
        return monthAfter;
    }

    public void setMonthAfter(String monthAfter) {
        this.monthAfter = monthAfter;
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

    public LocalDate getPaymentDateBefore() {
        return paymentDateBefore;
    }

    public void setPaymentDateBefore(LocalDate paymentDateBefore) {
        this.paymentDateBefore = paymentDateBefore;
    }

    public LocalDate getPaymentDateAfter() {
        return paymentDateAfter;
    }

    public void setPaymentDateAfter(LocalDate paymentDateAfter) {
        this.paymentDateAfter = paymentDateAfter;
    }

    public Long getAdminIdBefore() {
        return adminIdBefore;
    }

    public void setAdminIdBefore(Long adminIdBefore) {
        this.adminIdBefore = adminIdBefore;
    }

    public Long getChangedByAdminId() {
        return changedByAdminId;
    }

    public void setChangedByAdminId(Long changedByAdminId) {
        this.changedByAdminId = changedByAdminId;
    }

    public Long getAdminIdAfter() {
        return adminIdAfter;
    }

    public void setAdminIdAfter(Long adminIdAfter) {
        this.adminIdAfter = adminIdAfter;
    }

    public String getChangedByAdminName() {
        return changedByAdminName;
    }

    public void setChangedByAdminName(String changedByAdminName) {
        this.changedByAdminName = changedByAdminName;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}