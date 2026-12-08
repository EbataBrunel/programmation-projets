package com.group.save.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DailyWithdrawalDto {

    private LocalDate date;
    private BigDecimal totalAmount;

    public DailyWithdrawalDto(LocalDate date, BigDecimal totalAmount) {
        this.date = date;
        this.totalAmount = totalAmount;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

}
