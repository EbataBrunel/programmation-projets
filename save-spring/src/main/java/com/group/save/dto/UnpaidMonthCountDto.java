package com.group.save.dto;

import java.time.YearMonth;

public class UnpaidMonthCountDto {

    private YearMonth month;
    private Long count;

    public UnpaidMonthCountDto(YearMonth month, Long count) {
        this.month = month;
        this.count = count;
    }

    public YearMonth getMonth() {
        return month;
    }

    public Long getCount() {
        return count;
    }
}
