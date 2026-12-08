package com.group.save.dto;

import java.util.UUID;

public class UserPaymentCountDto {

    private Long userId;
    private UUID userPublicId;
    private String userLastName;
    private String userFirstName;
    private Long paymentCount;

    public UserPaymentCountDto(){}

    public UserPaymentCountDto(Long userId, UUID userPublicId, String userLastName, String userFirstName, Long paymentCount) {
        this.userId = userId;
        this.userPublicId = userPublicId;
        this.userLastName = userLastName;
        this.userFirstName = userFirstName;
        this.paymentCount = paymentCount;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public UUID getUserPublicId() {
        return userPublicId;
    }

    public void setUserPublicId(UUID userPublicId) {
        this.userPublicId = userPublicId;
    }

    public String getUserLastName() {
        return userLastName;
    }

    public void setUserLastName(String userLastName) {
        this.userLastName = userLastName;
    }

    public String getUserFirstName() {
        return userFirstName;
    }

    public void setUserFirstName(String userFirstName) {
        this.userFirstName = userFirstName;
    }

    public Long getPaymentCount() {
        return paymentCount;
    }

    public void setPaymentCount(Long paymentCount) {
        this.paymentCount = paymentCount;
    }
}
