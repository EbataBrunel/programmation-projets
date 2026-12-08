package com.group.save.dto;

import java.math.BigDecimal;
import java.util.List;

public class CustomerWithdrawalDto {

    private Long customerId;
    private String customerName;
    private BigDecimal totalAmount;
    private List<WithdrawalCardDto> cards;

    public CustomerWithdrawalDto(
            Long customerId,
            String customerName,
            BigDecimal totalAmount,
            List<WithdrawalCardDto> cards
    ) {
        this.customerId = customerId;
        this.customerName = customerName;
        this.totalAmount = totalAmount;
        this.cards = cards;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public List<WithdrawalCardDto> getCards() {
        return cards;
    }

    public void setCards(List<WithdrawalCardDto> cards) {
        this.cards = cards;
    }
}
