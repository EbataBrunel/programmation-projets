package com.group.save.dto;

import java.math.BigDecimal;
import java.util.UUID;

public class DepositsByCardCountDto {

    private Long id;

    private UUID publicId;

    private String number;

    private Boolean isClosed;

    private Boolean isFinished;

    private Boolean isWithdrawn;

    private BigDecimal amount;

    private BigDecimal amountTotal;

    private BigDecimal authorizedTotal;

    private BigDecimal withdrawnTotal;

    private Long totalDeposit;

    public DepositsByCardCountDto(){}

    public DepositsByCardCountDto(Long id, UUID publicId, String number, Boolean isClosed, Boolean isFinished, Boolean isWithdrawn, BigDecimal amount, BigDecimal amountTotal, BigDecimal authorizedTotal, BigDecimal withdrawnTotal, Long totalDeposit) {
        this.id = id;
        this.publicId = publicId;
        this.number = number;
        this.isClosed = isClosed;
        this.isFinished = isFinished;
        this.isWithdrawn = isWithdrawn;
        this.amount = amount;
        this.amountTotal = amountTotal;
        this.authorizedTotal = authorizedTotal;
        this.withdrawnTotal = withdrawnTotal;
        this.totalDeposit = totalDeposit;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public String getNumber() {
        return number;
    }

    public void setNumber(String number) {
        this.number = number;
    }

    public Boolean getClosed() {
        return isClosed;
    }

    public void setClosed(Boolean closed) {
        isClosed = closed;
    }

    public Boolean getFinished() {
        return isFinished;
    }

    public void setFinished(Boolean finished) {
        isFinished = finished;
    }

    public Boolean getWithdrawn() {
        return isWithdrawn;
    }

    public void setWithdrawn(Boolean withdrawn) {
        isWithdrawn = withdrawn;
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

    public BigDecimal getAuthorizedTotal() {
        return authorizedTotal;
    }

    public void setAuthorizedTotal(BigDecimal authorizedTotal) {
        this.authorizedTotal = authorizedTotal;
    }

    public BigDecimal getWithdrawnTotal() {
        return withdrawnTotal;
    }

    public void setWithdrawnTotal(BigDecimal withdrawnTotal) {
        this.withdrawnTotal = withdrawnTotal;
    }

    public Long getTotalDeposit() {
        return totalDeposit;
    }

    public void setTotalDeposit(Long totalDeposit) {
        this.totalDeposit = totalDeposit;
    }
}
