package com.group.save.dto;

public class PaymentCountByYearDto {
    private Integer year;
    private Long countPayment;

    public PaymentCountByYearDto(){}

    public PaymentCountByYearDto(Integer year, Long countPayment) {
        this.year = year;
        this.countPayment = countPayment;
    }

    public Integer getYear() {
        return year;
    }

    public void setYear(Integer year) {
        this.year = year;
    }

    public Long getCountPayment() {
        return countPayment;
    }

    public void setCountPayment(Long countPayment) {
        this.countPayment = countPayment;
    }
}
