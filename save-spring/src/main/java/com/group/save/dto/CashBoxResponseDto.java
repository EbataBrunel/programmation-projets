package com.group.save.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class CashBoxResponseDto {

    private Long id;

    private UUID publicId;

    private String cashBoxType;

    private BigDecimal amount;

    private String cashBoxNature;

    private String comment;

    private LocalDateTime createdAt;

    private Long userId;

    private String userName;

    public CashBoxResponseDto(){}

    public CashBoxResponseDto(Long id, UUID publicId, String cashBoxType, BigDecimal amount, String cashBoxNature, String comment, LocalDateTime createdAt, Long userId, String userName) {
        this.id = id;
        this.publicId = publicId;
        this.cashBoxType = cashBoxType;
        this.amount = amount;
        this.cashBoxNature = cashBoxNature;
        this.comment = comment;
        this.createdAt = createdAt;
        this.userId = userId;
        this.userName = userName;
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

    public String getCashBoxType() {
        return cashBoxType;
    }

    public void setCashBoxType(String cashBoxType) {
        this.cashBoxType = cashBoxType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCashBoxNature() {
        return cashBoxNature;
    }

    public void setCashBoxNature(String cashBoxNature) {
        this.cashBoxNature = cashBoxNature;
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

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }
}
