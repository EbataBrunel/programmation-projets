package com.group.save.dto;
import java.time.YearMonth;

public class UnPaidMonthRequestDto {

    private Long userId;

    private YearMonth month;

    private String reason;

    public UnPaidMonthRequestDto(){}

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public YearMonth getMonth() {
        return month;
    }

    public void setMonth(YearMonth month) {
        this.month = month;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
