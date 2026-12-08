package com.group.save.dto;

import com.group.save.enums.ContractStatus;
import com.group.save.enums.ContractType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class ContractResponseDto {

    private Long id;

    private UUID publicId;

    private Long userId;

    private String userLastName;

    private String userFirstName;

    private LocalDate startDate;

    private LocalDate endDate;

    private BigDecimal monthlySalary;

    private ContractType contractType;

    private LocalDateTime createdAt;

    private Long adminId;

    private String adminLastName;

    private String adminFirstName;

    private ContractStatus contractStatus;

    public ContractResponseDto(){}

    public ContractResponseDto(Long id, UUID publicId, Long userId, String userLastName, String userFirstName, LocalDate startDate, LocalDate endDate, BigDecimal monthlySalary, ContractType contractType, LocalDateTime createdAt, Long adminId, String adminLastName, String adminFirstName, ContractStatus contractStatus) {
        this.id = id;
        this.publicId = publicId;
        this.userId = userId;
        this.userLastName = userLastName;
        this.userFirstName = userFirstName;
        this.startDate = startDate;
        this.endDate = endDate;
        this.monthlySalary = monthlySalary;
        this.contractType = contractType;
        this.createdAt = createdAt;
        this.adminId = adminId;
        this.adminLastName = adminLastName;
        this.adminFirstName = adminFirstName;
        this.contractStatus = contractStatus;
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

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public BigDecimal getMonthlySalary() {
        return monthlySalary;
    }

    public void setMonthlySalary(BigDecimal monthlySalary) {
        this.monthlySalary = monthlySalary;
    }

    public ContractType getContractType() {
        return contractType;
    }

    public void setContractType(ContractType contractType) {
        this.contractType = contractType;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public Long getAdminId() {
        return adminId;
    }

    public void setAdminId(Long adminId) {
        this.adminId = adminId;
    }

    public String getAdminLastName() {
        return adminLastName;
    }

    public void setAdminLastName(String adminLastName) {
        this.adminLastName = adminLastName;
    }

    public String getAdminFirstName() {
        return adminFirstName;
    }

    public void setAdminFirstName(String adminFirstName) {
        this.adminFirstName = adminFirstName;
    }

    public ContractStatus getContractStatus() {
        return contractStatus;
    }

    public void setContractStatus(ContractStatus contractStatus) {
        this.contractStatus = contractStatus;
    }
}
