package com.group.save.dto;

import java.time.LocalDate;
import java.util.UUID;

public class LoanPaymentCountDto {

    private Long loanRequestId;
    private UUID loanRequestPublicId;
    private String customerLastName;
    private String customerFirstName;
    private LocalDate startDate;
    private LocalDate endDate;
    private Long paymentCount;
    private Boolean finished;

    public LoanPaymentCountDto(){}

    public LoanPaymentCountDto(Long loanRequestId, UUID loanRequestPublicId, String customerLastName, String customerFirstName, LocalDate startDate, LocalDate endDate,Boolean finished, Long paymentCount) {
        this.loanRequestId = loanRequestId;
        this.loanRequestPublicId = loanRequestPublicId;
        this.customerLastName = customerLastName;
        this.customerFirstName = customerFirstName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.paymentCount = paymentCount;
        this.finished = finished;
    }

    public Long getLoanRequestId() {
        return loanRequestId;
    }

    public void setLoanRequestId(Long loanRequestId) {
        this.loanRequestId = loanRequestId;
    }

    public UUID getLoanRequestPublicId() {
        return loanRequestPublicId;
    }

    public void setLoanRequestPublicId(UUID loanRequestPublicId) {
        this.loanRequestPublicId = loanRequestPublicId;
    }

    public String getCustomerLastName() {
        return customerLastName;
    }

    public void setCustomerLastName(String customerLastName) {
        this.customerLastName = customerLastName;
    }

    public String getCustomerFirstName() {
        return customerFirstName;
    }

    public void setCustomerFirstName(String customerFirstName) {
        this.customerFirstName = customerFirstName;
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

    public Long getPaymentCount() {
        return paymentCount;
    }

    public void setPaymentCount(Long paymentCount) {
        this.paymentCount = paymentCount;
    }

    public Boolean getFinished() {
        return finished;
    }

    public void setFinished(Boolean finished) {
        this.finished = finished;
    }
}
