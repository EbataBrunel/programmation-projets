package com.group.save.dto;

import java.math.BigDecimal;

public class LoanRequestStatisticsDto {
    private BigDecimal sumAmount;
    private BigDecimal sumTotalAmount;
    private BigDecimal sumTotalPayment;
    private BigDecimal sumRemaining;
    private BigDecimal totalLoanRequest;

    public LoanRequestStatisticsDto(
            BigDecimal sumAmount,
            BigDecimal sumTotalAmount,
            BigDecimal sumTotalPayment,
            BigDecimal sumRemaining,
            BigDecimal totalLoanRequest
    ) {
        this.sumAmount = sumAmount;
        this.sumTotalAmount = sumTotalAmount;
        this.sumTotalPayment = sumTotalPayment;
        this.sumRemaining = sumRemaining;
        this.totalLoanRequest = totalLoanRequest;
    }

    public BigDecimal getSumAmount() {
        return sumAmount;
    }

    public void setSumAmount(BigDecimal sumAmount) {
        this.sumAmount = sumAmount;
    }

    public BigDecimal getSumTotalAmount() {
        return sumTotalAmount;
    }

    public void setSumTotalAmount(BigDecimal sumTotalAmount) {
        this.sumTotalAmount = sumTotalAmount;
    }

    public BigDecimal getSumTotalPayment() {
        return sumTotalPayment;
    }

    public void setSumTotalPayment(BigDecimal sumTotalPayment) {
        this.sumTotalPayment = sumTotalPayment;
    }

    public BigDecimal getSumRemaining() {
        return sumRemaining;
    }

    public void setSumRemaining(BigDecimal sumRemaining) {
        this.sumRemaining = sumRemaining;
    }

    public BigDecimal getTotalLoanRequest() {
        return totalLoanRequest;
    }

    public void setTotalLoanRequest(BigDecimal totalLoanRequest) {
        this.totalLoanRequest = totalLoanRequest;
    }
}
