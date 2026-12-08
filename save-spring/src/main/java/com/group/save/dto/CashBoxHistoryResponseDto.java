
package com.group.save.dto;

import com.group.save.enums.CashBoxNature;
import com.group.save.enums.CashBoxType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class CashBoxHistoryResponseDto {

    private Long id;
    private Long cashBoxId;
    private UUID cashBoxPublicId;
    private String operation;

    private CashBoxType cashBoxTypeBefore;
    private CashBoxType cashBoxTypeAfter;

    private BigDecimal amountBefore;
    private BigDecimal amountAfter;

    private CashBoxNature cashBoxNatureBefore;
    private CashBoxNature cashBoxNatureAfter;

    private String commentBefore;
    private String commentAfter;

    private Long userIdBefore;
    private Long userIdAfter;

    private String userNameBefore;
    private String userNameAfter;

    private LocalDateTime changedAt;

    public CashBoxHistoryResponseDto(){}

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCashBoxId() {
        return cashBoxId;
    }

    public void setCashBoxId(Long cashBoxId) {
        this.cashBoxId = cashBoxId;
    }

    public UUID getCashBoxPublicId() {
        return cashBoxPublicId;
    }

    public void setCashBoxPublicId(UUID cashBoxPublicId) {
        this.cashBoxPublicId = cashBoxPublicId;
    }

    public String getOperation() {
        return operation;
    }

    public void setOperation(String operation) {
        this.operation = operation;
    }

    public CashBoxType getCashBoxTypeBefore() {
        return cashBoxTypeBefore;
    }

    public void setCashBoxTypeBefore(CashBoxType cashBoxTypeBefore) {
        this.cashBoxTypeBefore = cashBoxTypeBefore;
    }

    public CashBoxType getCashBoxTypeAfter() {
        return cashBoxTypeAfter;
    }

    public void setCashBoxTypeAfter(CashBoxType cashBoxTypeAfter) {
        this.cashBoxTypeAfter = cashBoxTypeAfter;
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

    public CashBoxNature getCashBoxNatureBefore() {
        return cashBoxNatureBefore;
    }

    public void setCashBoxNatureBefore(CashBoxNature cashBoxNatureBefore) {
        this.cashBoxNatureBefore = cashBoxNatureBefore;
    }

    public CashBoxNature getCashBoxNatureAfter() {
        return cashBoxNatureAfter;
    }

    public void setCashBoxNatureAfter(CashBoxNature cashBoxNatureAfter) {
        this.cashBoxNatureAfter = cashBoxNatureAfter;
    }

    public String getCommentBefore() {
        return commentBefore;
    }

    public void setCommentBefore(String commentBefore) {
        this.commentBefore = commentBefore;
    }

    public String getCommentAfter() {
        return commentAfter;
    }

    public void setCommentAfter(String commentAfter) {
        this.commentAfter = commentAfter;
    }

    public Long getUserIdBefore() {
        return userIdBefore;
    }

    public void setUserIdBefore(Long userIdBefore) {
        this.userIdBefore = userIdBefore;
    }

    public Long getUserIdAfter() {
        return userIdAfter;
    }

    public void setUserIdAfter(Long userIdAfter) {
        this.userIdAfter = userIdAfter;
    }

    public String getUserNameBefore() {
        return userNameBefore;
    }

    public void setUserNameBefore(String userNameBefore) {
        this.userNameBefore = userNameBefore;
    }

    public String getUserNameAfter() {
        return userNameAfter;
    }

    public void setUserNameAfter(String userNameAfter) {
        this.userNameAfter = userNameAfter;
    }

    public LocalDateTime getChangedAt() {
        return changedAt;
    }

    public void setChangedAt(LocalDateTime changedAt) {
        this.changedAt = changedAt;
    }
}
