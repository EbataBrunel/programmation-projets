package com.group.save.dto;

import com.group.save.enums.LoanRequestStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.LocalDate;

public class LoanRequestProcessDto {

    @NotNull(message = "Le statut est obligatoire.")
    private LoanRequestStatus status;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal interestRate;

    @DecimalMin(
            value = "0.01",
            message = "La mensualité doit être supérieure à 0."
    )
    private BigDecimal monthlyPayment;

    private String adminComment;

    public LoanRequestProcessDto(){}

    // Getters & Setters

    public LoanRequestStatus getStatus() {
        return status;
    }

    public void setStatus(LoanRequestStatus status) {
        this.status = status;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getMonthlyPayment() {
        return monthlyPayment;
    }

    public void setMonthlyPayment(BigDecimal monthlyPayment) {
        this.monthlyPayment = monthlyPayment;
    }

    public String getAdminComment() {
        return adminComment;
    }

    public void setAdminComment(String adminComment) {
        this.adminComment = adminComment;
    }

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }
}