package com.group.save.dto;

import java.math.BigDecimal;

public class RecipeDto {

    private BigDecimal totalCardClosed;
    private BigDecimal totalCardCloseRetrieved;
    private BigDecimal totalCardCloseRetrievedCustomer;
    private BigDecimal totalCardInProgress;
    private BigDecimal totalCardInProgressRetrieved;
    private BigDecimal totalCardInProgressRetrievedCustomer;
    private BigDecimal totalCardClosedPending;
    private BigDecimal totalCardClosedPendingRetrieved;
    private BigDecimal totalCardClosedPendingRetrievedCustomer;

    public RecipeDto(){}

    public RecipeDto(BigDecimal totalCardClosed, BigDecimal totalCardCloseRetrieved, BigDecimal totalCardCloseRetrievedCustomer, BigDecimal totalCardInProgress, BigDecimal totalCardInProgressRetrieved, BigDecimal totalCardInProgressRetrievedCustomer, BigDecimal totalCardClosedPending, BigDecimal totalCardClosedPendingRetrieved, BigDecimal totalCardClosedPendingRetrievedCustomer) {
        this.totalCardClosed = totalCardClosed;
        this.totalCardCloseRetrieved = totalCardCloseRetrieved;
        this.totalCardCloseRetrievedCustomer = totalCardCloseRetrievedCustomer;
        this.totalCardInProgress = totalCardInProgress;
        this.totalCardInProgressRetrieved = totalCardInProgressRetrieved;
        this.totalCardInProgressRetrievedCustomer = totalCardInProgressRetrievedCustomer;
        this.totalCardClosedPending = totalCardClosedPending;
        this.totalCardClosedPendingRetrieved = totalCardClosedPendingRetrieved;
        this.totalCardClosedPendingRetrievedCustomer = totalCardClosedPendingRetrievedCustomer;
    }

    public BigDecimal getTotalCardClosed() {
        return totalCardClosed;
    }

    public void setTotalCardClosed(BigDecimal totalCardClosed) {
        this.totalCardClosed = totalCardClosed;
    }

    public BigDecimal getTotalCardCloseRetrievedCustomer() {
        return totalCardCloseRetrievedCustomer;
    }

    public void setTotalCardCloseRetrievedCustomer(BigDecimal totalCardCloseRetrievedCustomer) {
        this.totalCardCloseRetrievedCustomer = totalCardCloseRetrievedCustomer;
    }

    public BigDecimal getTotalCardCloseRetrieved() {
        return totalCardCloseRetrieved;
    }

    public void setTotalCardCloseRetrieved(BigDecimal totalCardCloseRetrieved) {
        this.totalCardCloseRetrieved = totalCardCloseRetrieved;
    }

    public BigDecimal getTotalCardInProgress() {
        return totalCardInProgress;
    }

    public void setTotalCardInProgress(BigDecimal totalCardInProgress) {
        this.totalCardInProgress = totalCardInProgress;
    }

    public BigDecimal getTotalCardInProgressRetrievedCustomer() {
        return totalCardInProgressRetrievedCustomer;
    }

    public void setTotalCardInProgressRetrievedCustomer(BigDecimal totalCardInProgressRetrievedCustomer) {
        this.totalCardInProgressRetrievedCustomer = totalCardInProgressRetrievedCustomer;
    }

    public BigDecimal getTotalCardInProgressRetrieved() {
        return totalCardInProgressRetrieved;
    }

    public void setTotalCardInProgressRetrieved(BigDecimal totalCardInProgressRetrieved) {
        this.totalCardInProgressRetrieved = totalCardInProgressRetrieved;
    }

    public BigDecimal getTotalCardClosedPending() {
        return totalCardClosedPending;
    }

    public void setTotalCardClosedPending(BigDecimal totalCardClosedPending) {
        this.totalCardClosedPending = totalCardClosedPending;
    }

    public BigDecimal getTotalCardClosedPendingRetrieved() {
        return totalCardClosedPendingRetrieved;
    }

    public void setTotalCardClosedPendingRetrieved(BigDecimal totalCardClosedPendingRetrieved) {
        this.totalCardClosedPendingRetrieved = totalCardClosedPendingRetrieved;
    }

    public BigDecimal getTotalCardClosedPendingRetrievedCustomer() {
        return totalCardClosedPendingRetrievedCustomer;
    }

    public void setTotalCardClosedPendingRetrievedCustomer(BigDecimal totalCardClosedPendingRetrievedCustomer) {
        this.totalCardClosedPendingRetrievedCustomer = totalCardClosedPendingRetrievedCustomer;
    }
}
