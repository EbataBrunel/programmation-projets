package com.group.save.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class DepositPdfDto {

    private UUID publicId;

    private String userName;

    private BigDecimal amount;

    private LocalDateTime date;

    public DepositPdfDto(){}

    public DepositPdfDto(UUID publicId, BigDecimal amount, String userName, LocalDateTime date) {
        this.publicId = publicId;
        this.amount = amount;
        this.userName = userName;
        this.date = date;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}
