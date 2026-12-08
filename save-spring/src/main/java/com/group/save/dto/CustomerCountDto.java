package com.group.save.dto;

import java.util.UUID;

public class CustomerCountDto {
    private Long id;
    private UUID publicId;
    private String customerLastName;
    private String customerFirstName;
    private Long total;

    public CustomerCountDto(Long id, UUID publicId, String customerLastName, String customerFirstName, Long total) {
        this.id = id;
        this.publicId = publicId;
        this.customerLastName = customerLastName;
        this.customerFirstName = customerFirstName;
        this.total = total;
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

    public Long getTotal() {
        return total;
    }

    public void setTotal(Long total) {
        this.total = total;
    }
}
