package com.group.save.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class WithdrawalCardDto {

    private Long id;
    private String number;
    private BigDecimal amount;
    private BigDecimal amountTotal;
    private Integer maxSpaceRemove;
    private LocalDateTime passageDate;

    public WithdrawalCardDto(
            Long id,
            String number,
            BigDecimal amount,
            BigDecimal amountTotal,
            Integer maxSpaceRemove,
            LocalDateTime passageDate
    ) {
        this.id = id;
        this.number = number;
        this.amount = amount;
        this.amountTotal = amountTotal;
        this.maxSpaceRemove = maxSpaceRemove;
        this.passageDate = passageDate;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getAmountTotal() {
        return amountTotal;
    }

    public void setAmountTotal(BigDecimal amountTotal) {
        this.amountTotal = amountTotal;
    }

    public Integer getMaxSpaceRemove() {
        return maxSpaceRemove;
    }

    public void setMaxSpaceRemove(Integer maxSpaceRemove) {
        this.maxSpaceRemove = maxSpaceRemove;
    }

    public LocalDateTime getPassageDate() {
        return passageDate;
    }

    public void setPassageDate(LocalDateTime passageDate) {
        this.passageDate = passageDate;
    }
}
