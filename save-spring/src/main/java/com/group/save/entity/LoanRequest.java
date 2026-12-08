package com.group.save.entity;

import com.group.save.enums.LoanRequestStatus;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "loan_requests")
public class LoanRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID publicId;

    /**
     * Client qui effectue la demande.
     */
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /**
     * Montant demandé par le client.
     */
    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    /**
     * Durée souhaitée du remboursement en mois.
     */
    @Column(nullable = false)
    private Integer durationMonths;

    /**
     * Motif de la demande.
     */
    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    /**
     * Date de début du prêt.
     * Null tant que la demande n'est pas validée.
     */
    @Column(nullable = true)
    private LocalDate startDate;

    /**
     * Date de fin du prêt.
     * Null tant que la demande n'est pas validée.
     */
    @Column(nullable = true)
    private LocalDate endDate;

    /**
     * Montant de la mensualité.
     * Null tant que la demande n'est pas validée.
     */
    @Column(precision = 15, scale = 2)
    private BigDecimal monthlyPayment;

    /**
     * Statut de la demande.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LoanRequestStatus status;

    /**
     * Date de création de la demande.
     */
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    /**
     * Date à laquelle la demande a été traitée.
     */
    @Column(nullable = true)
    private LocalDateTime processedAt;

    /**
     * Administrateur qui traite la demande.
     * Null lorsqu'elle vient juste d'être créée.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id")
    private User admin;

    /**
     * Commentaire de l'administrateur.
     */
    @Column(columnDefinition = "TEXT")
    private String adminComment;

    /**
     * Taux d'intérêt appliqué au prêt.
     * Exemple : 20.00 représente 20 %.
     */
    @Column(precision = 5, scale = 2)
    private BigDecimal interestRate;

    /**
     * Montant total du prêt après application des intérêts.
     */
    @Column(precision = 15, scale = 2)
    private BigDecimal totalAmount;

    /**
     * Montant total du remboursement paiement.
     */
    @Column(precision = 15, scale = 2)
    private BigDecimal totalPayment =  BigDecimal.ZERO;;

    /**
     * Verifier si le client a terminé son remboursement ou pas.
     */
    private Boolean finished;

    public LoanRequest(){}

    public BigDecimal getInterestRate() {
        return interestRate;
    }

    public void setInterestRate(BigDecimal interestRate) {
        this.interestRate = interestRate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getTotalPayment() {
        return totalPayment;
    }

    public void setTotalPayment(BigDecimal totalPayment) {
        this.totalPayment = totalPayment;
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

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Integer getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(Integer durationMonths) {
        this.durationMonths = durationMonths;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public BigDecimal getMonthlyPayment() {
        return monthlyPayment;
    }

    public void setMonthlyPayment(BigDecimal monthlyPayment) {
        this.monthlyPayment = monthlyPayment;
    }

    public LoanRequestStatus getStatus() {
        return status;
    }

    public void setStatus(LoanRequestStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getProcessedAt() {
        return processedAt;
    }

    public void setProcessedAt(LocalDateTime processedAt) {
        this.processedAt = processedAt;
    }

    public User getAdmin() {
        return admin;
    }

    public void setAdmin(User admin) {
        this.admin = admin;
    }

    public String getAdminComment() {
        return adminComment;
    }

    public void setAdminComment(String adminComment) {
        this.adminComment = adminComment;
    }

    public Boolean getFinished() {
        return finished;
    }

    public void setFinished(Boolean finished) {
        this.finished = finished;
    }

    @PrePersist
    protected void onCreate() {

        if (publicId == null) {
            publicId = UUID.randomUUID();
        }

        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }

        if (status == null) {
            status = LoanRequestStatus.EN_ATTENTE;
        }

        if (finished == null) {
            finished = false;
        }

        if (totalPayment == null) {
            totalPayment = BigDecimal.ZERO;
        }
    }

    // Getters & Setters
}