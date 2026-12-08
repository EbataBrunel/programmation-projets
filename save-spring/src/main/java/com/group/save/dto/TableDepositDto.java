package com.group.save.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class TableDepositDto {

    private Integer number;
    private BigDecimal amount;
    private String signature;
    private LocalDateTime date;

    public TableDepositDto(){}

    public TableDepositDto(Integer number, BigDecimal amount, String signature, LocalDateTime date) {
        this.number = number;
        this.amount = amount;
        this.signature = signature;
        this.date = date;
    }

    public Integer getNumber() {
        return number;
    }

    public void setNumber(Integer number) {
        this.number = number;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getSignature() {
        return signature;
    }

    public void setSignature(String signature) {
        this.signature = signature;
    }

    public LocalDateTime getDate() {
        return date;
    }

    public void setDate(LocalDateTime date) {
        this.date = date;
    }
}
