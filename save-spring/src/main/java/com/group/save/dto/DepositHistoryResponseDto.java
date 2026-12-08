package com.group.save.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class DepositHistoryResponseDto {

    private Long id;

    private Long depositId;

    private UUID depositPublicId;

    private String operation;

    private BigDecimal amountBefore;

    private BigDecimal amountAfter;

    private Long cardIdBefore;

    private String cardNumBefore;

    private Long cardIdAfter;

    private String cardNumAfter;

    private Long ownerUserIdBefore;

    private String ownerUserNameBefore;

    private Long ownerUserIdAfter;

    private String ownerUserNameAfter;

    private Long changedByUserId;

    private String changedByUserName;

    private LocalDateTime changedAt;

    public DepositHistoryResponseDto(){}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDepositId() {
        return depositId;
    }

    public void setDepositId(Long depositId) {
        this.depositId = depositId;
    }

    public UUID getDepositPublicId() {
        return depositPublicId;
    }

    public void setDepositPublicId(UUID depositPublicId) {
        this.depositPublicId = depositPublicId;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public BigDecimal getAmountBefore() {
        return amountBefore;
    }

    public void setAmountBefore(BigDecimal amountBefore) {
        this.amountBefore = amountBefore;
    }

    public BigDecimal getAmountAfter() {
        return amountAfter;
    }

    public void setAmountAfter(BigDecimal amountAfter) {
        this.amountAfter = amountAfter;
    }

    public Long getCardIdBefore() {
        return cardIdBefore;
    }

    public void setCardIdBefore(Long cardIdBefore) {
        this.cardIdBefore = cardIdBefore;
    }

    public String getCardNumBefore() {
        return cardNumBefore;
    }

    public void setCardNumBefore(String cardNumBefore) {
        this.cardNumBefore = cardNumBefore;
    }

    public Long getCardIdAfter() {
        return cardIdAfter;
    }

    public void setCardIdAfter(Long cardIdAfter) {
        this.cardIdAfter = cardIdAfter;
    }

    public String getCardNumAfter() {
        return cardNumAfter;
    }

    public void setCardNumAfter(String cardNumAfter) {
        this.cardNumAfter = cardNumAfter;
    }

    public Long getOwnerUserIdBefore() {
        return ownerUserIdBefore;
    }

    public void setOwnerUserIdBefore(Long ownerUserIdBefore) {
        this.ownerUserIdBefore = ownerUserIdBefore;
    }

    public String getOwnerUserNameBefore() {
        return ownerUserNameBefore;
    }

    public void setOwnerUserNameBefore(String ownerUserNameBefore) {
        this.ownerUserNameBefore = ownerUserNameBefore;
    }

    public Long getOwnerUserIdAfter() {
        return ownerUserIdAfter;
    }

    public void setOwnerUserIdAfter(Long ownerUserIdAfter) {
        this.ownerUserIdAfter = ownerUserIdAfter;
    }

    public String getOwnerUserNameAfter() {
        return ownerUserNameAfter;
    }

    public void setOwnerUserNameAfter(String ownerUserNameAfter) {
        this.ownerUserNameAfter = ownerUserNameAfter;
    }

    public Long getChangedByUserId() {
        return changedByUserId;
    }

    public void setChangedByUserId(Long changedByUserId) {
        this.changedByUserId = changedByUserId;
    }

    public String getChangedByUserName() {
        return changedByUserName;
    }

    public void setChangedByUserName(String changedByUserName) {
        this.changedByUserName = changedByUserName;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
