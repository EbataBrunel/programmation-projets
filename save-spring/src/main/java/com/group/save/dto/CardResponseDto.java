package com.group.save.dto;

import jakarta.persistence.Column;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public class CardResponseDto {

    private Long id;

    private UUID publicId;

    private String number;

    private Integer maxDeposit;

    private Integer maxSpaceRemove;

    private BigDecimal amount;

    private BigDecimal firstDeposit;

    private BigDecimal authorizedTotal;

    private BigDecimal amountTotal;

    private BigDecimal withdrawnTotal;

    private LocalDate startDate;

    private LocalDateTime endDate;

    private LocalDateTime withdrawnDate;

    private LocalDateTime passageDate;

    private Boolean isClosed; // Verifier si la carte est terminée

    private Boolean isFinished; // Verifier si le client à rempli toutes les cases

    private Boolean isWithdrawn; // Verifier si le rerait a été fait

    private Long customerId;
    private String customerLastName;
    private String customerFirstName;

    private Long userId;
    private String userLastName;
    private String userFirstName;

    private List<DepositResponseDto> deposits;

    public CardResponseDto(){}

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

    public Integer getMaxDeposit() {
        return maxDeposit;
    }

    public void setMaxDeposit(Integer maxDeposit) {
        this.maxDeposit = maxDeposit;
    }

    public Integer getMaxSpaceRemove() {
        return maxSpaceRemove;
    }

    public void setMaxSpaceRemove(Integer maxSpaceRemove) {
        this.maxSpaceRemove = maxSpaceRemove;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public BigDecimal getFirstDeposit() {
        return firstDeposit;
    }

    public void setFirstDeposit(BigDecimal firstDeposit) {
        this.firstDeposit = firstDeposit;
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

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public LocalDateTime getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDateTime endDate) {
        this.endDate = endDate;
    }

    public LocalDateTime getWithdrawnDate() {
        return withdrawnDate;
    }

    public void setWithdrawnDate(LocalDateTime withdrawnDate) {
        this.withdrawnDate = withdrawnDate;
    }

    public LocalDateTime getPassageDate() {
        return passageDate;
    }

    public void setPassageDate(LocalDateTime passageDate) {
        this.passageDate = passageDate;
    }

    public Boolean getClosed() {
        return isClosed;
    }

    public void setClosed(Boolean closed) {
        isClosed = closed;
    }

    public Boolean getWithdrawn() {
        return isWithdrawn;
    }

    public void setWithdrawn(Boolean withdrawn) {
        isWithdrawn = withdrawn;
    }

    public Boolean getFinished() {
        return isFinished;
    }

    public void setFinished(Boolean finished) {
        isFinished = finished;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public void setCustomerId(Long customerId) {
        this.customerId = customerId;
    }

    public String getCustomerLastName() {
        return customerLastName;
    }

    public void setCustomerLastName(String customerLastName) {
        this.customerLastName = customerLastName;
    }

    public String getCustomerFirstName() {
        return customerFirstName;
    }

    public void setCustomerFirstName(String customerFirstName) {
        this.customerFirstName = customerFirstName;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getUserLastName() {
        return userLastName;
    }

    public void setUserLastName(String userLastName) {
        this.userLastName = userLastName;
    }

    public String getUserFirstName() {
        return userFirstName;
    }

    public void setUserFirstName(String userFirstName) {
        this.userFirstName = userFirstName;
    }

    public List<DepositResponseDto> getDeposits() {
        return deposits;
    }

    public void setDeposits(List<DepositResponseDto> deposits) {
        this.deposits = deposits;
    }
}
