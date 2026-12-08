package com.group.save.dto;

import com.group.save.enums.CashBoxType;

public class CashBoxTypeCountDto {

    private CashBoxType cashBoxType;

    private Long cashBoxCount;

    public CashBoxTypeCountDto(CashBoxType cashBoxType, Long cashBoxCount) {
        this.cashBoxType = cashBoxType;
        this.cashBoxCount = cashBoxCount;
    }

    public CashBoxType getCashBoxType() {
        return cashBoxType;
    }

    public void setCashBoxType(CashBoxType cashBoxType) {
        this.cashBoxType = cashBoxType;
    }

    public Long getCashBoxCount() {
        return cashBoxCount;
    }

    public void setCashBoxCount(Long cashBoxCount) {
        this.cashBoxCount = cashBoxCount;
    }
}
