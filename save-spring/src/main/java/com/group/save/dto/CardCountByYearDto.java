package com.group.save.dto;


public class CardCountByYearDto {

    private Integer year;
    private Long count;

    public CardCountByYearDto(Integer year, Long count) {
        this.year = year;
        this.count = count;
    }

    public Integer getYear() {
        return year;
    }

    public Long getCount() {
        return count;
    }

}
