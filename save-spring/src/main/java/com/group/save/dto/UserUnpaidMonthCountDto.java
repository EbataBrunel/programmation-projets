package com.group.save.dto;

import java.util.UUID;

public class UserUnpaidMonthCountDto {

    private Long userId;
    private UUID userPublicId;
    private String userLastName;
    private String userFirstName;
    private Long unpaidMonthCount;

    public UserUnpaidMonthCountDto(Long userId, UUID userPublicId, String userLastName, String userFirstName, Long unpaidMonthCount) {
        this.userId = userId;
        this.userPublicId = userPublicId;
        this.userLastName = userLastName;
        this.userFirstName = userFirstName;
        this.unpaidMonthCount = unpaidMonthCount;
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

    public Long getUnpaidMonthCount() {
        return unpaidMonthCount;
    }

    public void setUnpaidMonthCount(Long unpaidMonthCount) {
        this.unpaidMonthCount = unpaidMonthCount;
    }
}
