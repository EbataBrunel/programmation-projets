package com.group.save.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DepositRequestDto {

    private Long cardId;

    private BigDecimal amount;

    public DepositRequestDto(){}

    public DepositRequestDto(Long cardId, BigDecimal amount) {
        this.cardId = cardId;
        this.amount = amount;
    }

    public Long getCardId() {
        return cardId;
    }

    public void setCardId(Long cardId) {
        this.cardId = cardId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

}
