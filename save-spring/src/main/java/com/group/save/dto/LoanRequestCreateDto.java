package com.group.save.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public class LoanRequestCreateDto {

    private Long customerId;

    @NotNull(message = "Le montant est obligatoire.")
    @DecimalMin(
            value = "0.01",
            message = "Le montant doit être supérieur à 0."
    )
    private BigDecimal amount;

    @NotNull(message = "La durée est obligatoire.")
    @Min(
            value = 1,
            message = "La durée doit être d'au moins 1 mois."
    )
    private Integer durationMonths;

    @NotBlank(message = "Le motif est obligatoire.")
    private String reason;

    public LoanRequestCreateDto(){}

    // Getters & Setters

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public Integer getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(Integer durationMonths) {
        this.durationMonths = durationMonths;
    }
}