package com.group.save.dto;

import com.group.save.enums.SalaryPaymentMethod;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;

public class SalaryPaymentRequestDto {

    @NotNull(message = "L'identifiant de l'utilisateur est obligatoire")
    private Long userId;

    @NotNull(message = "Le mois du salaire est obligatoire")
    private YearMonth salaryMonth;

    @NotNull(message = "Le montant brut est obligatoire")
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal grossAmount;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal deduction = BigDecimal.ZERO;

    @DecimalMin(value = "0.0", inclusive = true)
    private BigDecimal indemnity = BigDecimal.ZERO;

    @NotNull(message = "La date de paiement est obligatoire")
    private LocalDateTime paymentDate;

    @NotNull(message = "Le moyen de paiement est obligatoire")
    private SalaryPaymentMethod paymentMethod;

    @Size(max = 500)
    private String description;

    @Size(max = 1000)
    private String notes;

    public SalaryPaymentRequestDto(){}

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public YearMonth getSalaryMonth() {
        return salaryMonth;
    }

    public void setSalaryMonth(YearMonth salaryMonth) {
        this.salaryMonth = salaryMonth;
    }

    public BigDecimal getGrossAmount() {
        return grossAmount;
    }

    public void setGrossAmount(BigDecimal grossAmount) {
        this.grossAmount = grossAmount;
    }

    public BigDecimal getDeduction() {
        return deduction;
    }

    public void setDeduction(BigDecimal deduction) {
        this.deduction = deduction;
    }

    public BigDecimal getIndemnity() {
        return indemnity;
    }

    public void setIndemnity(BigDecimal indemnity) {
        this.indemnity = indemnity;
    }

    public SalaryPaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(SalaryPaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }
}


