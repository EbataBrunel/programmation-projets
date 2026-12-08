package com.group.save.entity;

import com.group.save.enums.SalaryPaymentMethod;
import com.group.save.enums.SalaryPaymentStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.UUID;

@Entity
@Table(
        name = "salary_payments",
        indexes = {
                @Index(name = "idx_salary_payment_user", columnList = "user_id"),
                @Index(name = "idx_salary_payment_admin", columnList = "admin_id"),
                @Index(name = "idx_salary_payment_date", columnList = "payment_date"),
                @Index(name = "idx_salary_payment_status", columnList = "status")
        }
)
public class SalaryPayment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * Référence unique du paiement
     */
    @Column(nullable = false,unique = true,length = 50
    )
    private String reference;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID publicId;

    /**
     * Utilisateur / employé qui reçoit son salaire
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /**
     * Admin qui effectue ou valide le paiement
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin;

    /**
     * Période concernée par le salaire.
     * Exemple : 2026-09
     */
    @Column(nullable = false)
    private YearMonth salaryMonth;

    /**
     * Montant brut
     */
    @Column(nullable = false, precision = 15, scale = 2
    )
    private BigDecimal grossAmount;

    /**
     * Retenues éventuelles
     */
    @Column(precision = 15, scale = 2)
    private BigDecimal deduction = BigDecimal.ZERO;

    /**
     * Retenues éventuelles
     */
    @Column(precision = 15, scale = 2)
    private BigDecimal indemnity = BigDecimal.ZERO;

    /**
     * Montant net réellement payé
     */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal netAmount;

    /**
     * Date réelle du paiement
     */
    @Column(name = "payment_date", nullable = false)
    private LocalDateTime paymentDate;

    /**
     * Statut du paiement
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 30)
    private SalaryPaymentStatus status;

    /**
     * Moyen de paiement
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    private SalaryPaymentMethod paymentMethod;

    /**
     * Description
     */
    @Column(length = 500)
    private String description;

    /**
     * Notes internes de l'administration
     */
    @Column(length = 1000)
    private String notes;

    /**
     * Date de création
     */
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Date de modification
     */
    @Column(name = "updated_at", nullable = true)
    private LocalDateTime updatedAt;

    public SalaryPayment(){}

    public SalaryPayment(String reference, User user, User admin, YearMonth salaryMonth, BigDecimal grossAmount, BigDecimal deduction, BigDecimal indemnity, BigDecimal netAmount, LocalDateTime paymentDate, SalaryPaymentStatus status, SalaryPaymentMethod paymentMethod, String description, String notes, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.reference = reference;
        this.user = user;
        this.admin = admin;
        this.salaryMonth = salaryMonth;
        this.grossAmount = grossAmount;
        this.deduction = deduction;
        this.indemnity = indemnity;
        this.netAmount = netAmount;
        this.paymentDate = paymentDate;
        this.status = status;
        this.paymentMethod = paymentMethod;
        this.description = description;
        this.notes = notes;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReference() {
        return reference;
    }

    public void setReference(String reference) {
        this.reference = reference;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public User getAdmin() {
        return admin;
    }

    public void setAdmin(User admin) {
        this.admin = admin;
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

    public BigDecimal getNetAmount() {
        return netAmount;
    }

    public void setNetAmount(BigDecimal netAmount) {
        this.netAmount = netAmount;
    }

    public LocalDateTime getPaymentDate() {
        return paymentDate;
    }

    public void setPaymentDate(LocalDateTime paymentDate) {
        this.paymentDate = paymentDate;
    }

    public SalaryPaymentStatus getStatus() {
        return status;
    }

    public void setStatus(SalaryPaymentStatus status) {
        this.status = status;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public SalaryPaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public void setPaymentMethod(SalaryPaymentMethod paymentMethod) {
        this.paymentMethod = paymentMethod;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }

    @PrePersist
    protected void onCreate() {
        if (publicId == null) {
            publicId = UUID.randomUUID();
        }

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }

}
