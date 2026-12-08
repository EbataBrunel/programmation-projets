package com.group.save.dto;

import java.math.BigDecimal;

public class RecipeCashBoxDto {

    private BigDecimal totalCashBoxLoyer;
    private BigDecimal totalCashBoxElectricity;
    private BigDecimal totalCashBoxInternent;
    private BigDecimal totalCashBoxPhone;
    private BigDecimal totalCashBoxAutreEntree;
    private BigDecimal totalCashBoxAutreSortie;
    private BigDecimal totalCashBoxEntree;
    private BigDecimal totalCashBoxSortie;
    private BigDecimal totalCashBox;
    private BigDecimal totalBankEntree;
    private BigDecimal totalBankSortie;
    private BigDecimal totalBank;

    public RecipeCashBoxDto(BigDecimal totalCashBoxLoyer, BigDecimal totalCashBoxElectricity, BigDecimal totalCashBoxPhone, BigDecimal totalCashBoxInternent, BigDecimal totalCashBoxAutreEntree, BigDecimal totalCashBoxAutreSortie, BigDecimal totalCashBoxEntree, BigDecimal totalCashBoxSortie, BigDecimal totalCashBox, BigDecimal totalBankEntree, BigDecimal totalBankSortie, BigDecimal totalBank) {
        this.totalCashBoxLoyer = totalCashBoxLoyer;
        this.totalCashBoxElectricity = totalCashBoxElectricity;
        this.totalCashBoxPhone = totalCashBoxPhone;
        this.totalCashBoxInternent = totalCashBoxInternent;
        this.totalCashBoxAutreEntree = totalCashBoxAutreEntree;
        this.totalCashBoxAutreSortie = totalCashBoxAutreSortie;
        this.totalCashBoxEntree = totalCashBoxEntree;
        this.totalCashBoxSortie = totalCashBoxSortie;
        this.totalCashBox = totalCashBox;
        this.totalBankEntree = totalBankEntree;
        this.totalBankSortie = totalBankSortie;
        this.totalBank = totalBank;
    }

    public BigDecimal getTotalCashBoxLoyer() {
        return totalCashBoxLoyer;
    }

    public void setTotalCashBoxLoyer(BigDecimal totalCashBoxLoyer) {
        this.totalCashBoxLoyer = totalCashBoxLoyer;
    }

    public BigDecimal getTotalCashBoxElectricity() {
        return totalCashBoxElectricity;
    }

    public void setTotalCashBoxElectricity(BigDecimal totalCashBoxElectricity) {
        this.totalCashBoxElectricity = totalCashBoxElectricity;
    }

    public BigDecimal getTotalCashBoxInternent() {
        return totalCashBoxInternent;
    }

    public void setTotalCashBoxInternent(BigDecimal totalCashBoxInternent) {
        this.totalCashBoxInternent = totalCashBoxInternent;
    }

    public BigDecimal getTotalCashBoxPhone() {
        return totalCashBoxPhone;
    }

    public void setTotalCashBoxPhone(BigDecimal totalCashBoxPhone) {
        this.totalCashBoxPhone = totalCashBoxPhone;
    }

    public BigDecimal getTotalCashBoxAutreEntree() {
        return totalCashBoxAutreEntree;
    }

    public void setTotalCashBoxAutreEntree(BigDecimal totalCashBoxAutreEntree) {
        this.totalCashBoxAutreEntree = totalCashBoxAutreEntree;
    }

    public BigDecimal getTotalCashBoxAutreSortie() {
        return totalCashBoxAutreSortie;
    }

    public void setTotalCashBoxAutreSortie(BigDecimal totalCashBoxAutreSortie) {
        this.totalCashBoxAutreSortie = totalCashBoxAutreSortie;
    }

    public BigDecimal getTotalCashBoxEntree() {
        return totalCashBoxEntree;
    }

    public void setTotalCashBoxEntree(BigDecimal totalCashBoxEntree) {
        this.totalCashBoxEntree = totalCashBoxEntree;
    }

    public BigDecimal getTotalCashBoxSortie() {
        return totalCashBoxSortie;
    }

    public void setTotalCashBoxSortie(BigDecimal totalCashBoxSortie) {
        this.totalCashBoxSortie = totalCashBoxSortie;
    }

    public BigDecimal getTotalCashBox() {
        return totalCashBox;
    }

    public void setTotalCashBox(BigDecimal totalCashBox) {
        this.totalCashBox = totalCashBox;
    }

    public BigDecimal getTotalBankEntree() {
        return totalBankEntree;
    }

    public void setTotalBankEntree(BigDecimal totalBankEntree) {
        this.totalBankEntree = totalBankEntree;
    }

    public BigDecimal getTotalBankSortie() {
        return totalBankSortie;
    }

    public void setTotalBankSortie(BigDecimal totalBankSortie) {
        this.totalBankSortie = totalBankSortie;
    }

    public BigDecimal getTotalBank() {
        return totalBank;
    }

    public void setTotalBank(BigDecimal totalBank) {
        this.totalBank = totalBank;
    }
}
