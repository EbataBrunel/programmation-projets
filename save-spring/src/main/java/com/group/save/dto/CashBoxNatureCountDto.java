package com.group.save.dto;

import com.group.save.enums.CashBoxNature;

public class CashBoxNatureCountDto {

    private CashBoxNature cashBoxNature;

    private Long cashBoxCount;

    public CashBoxNatureCountDto(CashBoxNature cashBoxNature, Long cashBoxCount) {
        this.cashBoxNature = cashBoxNature;
        this.cashBoxCount = cashBoxCount;
    }

    public CashBoxNature getCashBoxNature() {
        return cashBoxNature;
    }

    public void setCashBoxNature(CashBoxNature cashBoxNature) {
        this.cashBoxNature = cashBoxNature;
    }

    public Long getCashBoxCount() {
        return cashBoxCount;
    }

    public void setCashBoxCount(Long cashBoxCount) {
        this.cashBoxCount = cashBoxCount;
    }
}
