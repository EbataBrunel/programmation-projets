package com.group.save.dto;

import java.util.UUID;

public class UserContractCountDto {

    private Long userId;
    private UUID userPublicId;
    private String userLastName;
    private String userFirstName;
    private Long contractCount;

    public UserContractCountDto(Long userId, UUID userPublicId, String userLastName, String userFirstName, Long contractCount) {
        this.userId = userId;
        this.userPublicId = userPublicId;
        this.userLastName = userLastName;
        this.userFirstName = userFirstName;
        this.contractCount = contractCount;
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

    public Long getContractCount() {
        return contractCount;
    }

    public void setContractCount(Long contractCount) {
        this.contractCount = contractCount;
    }
}
