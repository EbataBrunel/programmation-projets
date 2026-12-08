package com.group.save.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.UUID;

public class LoanPaymentResponseDto {

    private Long id;

    private UUID publicId;

    private Long loanRequestId;

    private String loanCustomerLastName;

    private String loanCustomerFirstName;

    private BigDecimal amount;

    private YearMonth month;

    private String comment;

    private LocalDateTime createdAt;

    private LocalDate paymentDate;

    private Long adminId;

    private String adminLastName;

    private String adminFirstName;

    public LoanPaymentResponseDto(){}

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

    public Long getLoanRequestId() {
        return loanRequestId;
    }

    public void setLoanRequestId(Long loanRequestId) {
        this.loanRequestId = loanRequestId;
    }

    public String getLoanCustomerLastName() {
        return loanCustomerLastName;
    }

    public void setLoanCustomerLastName(String loanCustomerLastName) {
        this.loanCustomerLastName = loanCustomerLastName;
    }

    public String getLoanCustomerFirstName() {
        return loanCustomerFirstName;
    }

    public void setLoanCustomerFirstName(String loanCustomerFirstName) {
        this.loanCustomerFirstName = loanCustomerFirstName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public YearMonth getMonth() {
        return month;
    }

    public void setMonth(YearMonth month) {
        this.month = month;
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

    public LocalDate getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDate paymentDate) {
        this.paymentDate = paymentDate;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getAdminLastName() {
        return adminLastName;
    }

    public void setAdminLastName(String adminLastName) {
        this.adminLastName = adminLastName;
    }

    public String getAdminFirstName() {
        return adminFirstName;
    }

    public void setAdminFirstName(String adminFirstName) {
        this.adminFirstName = adminFirstName;
    }
}