package com.group.save.dto;

import java.math.BigDecimal;

public class MonthlyCardStatisticsDto {

    private Integer month;
    private BigDecimal amountTotal;
    private BigDecimal withdrawnTotal;

    public MonthlyCardStatisticsDto(
            Integer month,
            BigDecimal amountTotal,
            BigDecimal withdrawnTotal) {
        this.month = month;
        this.amountTotal = amountTotal;
        this.withdrawnTotal = withdrawnTotal;
    }


    public Integer getMonth() {
        return month;
    }

    public BigDecimal getAmountTotal() {
        return amountTotal;
    }

    public BigDecimal getWithdrawnTotal() {
        return withdrawnTotal;
    }
}
