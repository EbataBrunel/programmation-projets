package com.group.save.dto;

import java.util.UUID;

public class DepositCountByCustomerDTO {

    private Long customerId;
    private UUID customerPublicId;
    private String lastName;
    private String firstName;
    private Long depositCount;

    public DepositCountByCustomerDTO(Long customerId, UUID customerPublicId, String lastName, String firstName, Long depositCount) {
        this.customerId = customerId;
        this.customerPublicId = customerPublicId;
        this.lastName = lastName;
        this.firstName = firstName;
        this.depositCount = depositCount;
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

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public Long getDepositCount() {
        return depositCount;
    }

    public void setDepositCount(Long depositCount) {
        this.depositCount = depositCount;
    }
}
