package com.group.save.dto;

import java.util.UUID;

public class CustomerLoanRequestCountDto {

    private Long customerId;
    private UUID customerPublicId;
    private String customerLastName;
    private String customerFirstName;
    private Long loanRequestCount;

    public CustomerLoanRequestCountDto(){}

    public CustomerLoanRequestCountDto(Long customerId, UUID customerPublicId, String customerLastName, String customerFirstName, Long loanRequestCount) {
        this.customerId = customerId;
        this.customerPublicId = customerPublicId;
        this.customerLastName = customerLastName;
        this.customerFirstName = customerFirstName;
        this.loanRequestCount = loanRequestCount;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public UUID getCustomerPublicId() {
        return customerPublicId;
    }

    public void setCustomerPublicId(UUID customerPublicId) {
        this.customerPublicId = customerPublicId;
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

    public Long getLoanRequestCount() {
        return loanRequestCount;
    }

    public void setLoanRequestCount(Long loanRequestCount) {
        this.loanRequestCount = loanRequestCount;
    }
}
