package com.group.save.dto;


import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class CardRequestDto {

    @NotNull(message = "Le montant est obligatoire")
    @DecimalMin(value = "0.0", inclusive = true, message = "Le montant doit être positif")
    private BigDecimal amount;

    @DecimalMin(value = "0.0", inclusive = true, message = "Le premier dépôt doit être positif")
    private BigDecimal firstDeposit;

    private Long customerId;

    public CardRequestDto(){}

    public CardRequestDto(BigDecimal amount, BigDecimal firstDeposit, Long customerId) {
        this.amount = amount;
        this.firstDeposit = firstDeposit;
        this.customerId = customerId;
    }

    public BigDecimal getFirstDeposit() {
        return firstDeposit;
    }

    public void setFirstDeposit(BigDecimal firstDeposit) {
        this.firstDeposit = firstDeposit;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }
}
