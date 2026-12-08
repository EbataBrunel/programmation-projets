package com.group.save.dto;

import com.group.save.enums.CashBoxNature;
import com.group.save.enums.CashBoxType;

import java.math.BigDecimal;

public class CashBoxRequestDto {

    private CashBoxType cashBoxType;

    private BigDecimal amount;

    private CashBoxNature cashBoxNature;

    private String comment;

    private Long userId;

    public CashBoxRequestDto(CashBoxType cashBoxType, BigDecimal amount, CashBoxNature cashBoxNature, String comment, Long userId) {
        this.cashBoxType = cashBoxType;
        this.amount = amount;
        this.cashBoxNature = cashBoxNature;
        this.comment = comment;
        this.userId = userId;
    }

    public CashBoxType getCashBoxType() {
        return cashBoxType;
    }

    public void setCashBoxType(CashBoxType cashBoxType) {
        this.cashBoxType = cashBoxType;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public CashBoxNature getCashBoxNature() {
        return cashBoxNature;
    }

    public void setCashBoxNature(CashBoxNature cashBoxNature) {
        this.cashBoxNature = cashBoxNature;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
