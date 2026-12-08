package com.group.save.entity;

import jakarta.persistence.*;
import org.hibernate.envers.Audited;
import org.hibernate.envers.NotAudited;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "cards")
@Audited
public class Card {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, updatable = false)
    private UUID publicId;

    @Column(name = "number", length = 8, nullable = false, unique = true, updatable = false)
    private String number;

    @Column(nullable = false)
    private Integer maxDeposit;

    @Column(nullable = false)
    private Integer maxSpaceRemove = 2;

    @Column(nullable = false)
    private BigDecimal amount;

    @Column(nullable = true)
    private BigDecimal firstDeposit;

    @Column(nullable = false)
    private BigDecimal authorizedTotal;

    @Column(nullable = true)
    private BigDecimal amountTotal;

    @Column(nullable = true)
    private BigDecimal withdrawnTotal;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = true)
    private LocalDateTime endDate;

    @Column(nullable = true)
    private LocalDateTime withdrawnDate;

    @Column(nullable = true)
    private LocalDateTime passageDate;

    @Column(nullable = false)
    private Boolean isClosed; // Verifier si la carte est terminée

    @Column(nullable = false)
    private Boolean isFinished; // Verifier si le client à rempli toutes les cases

    @Column(nullable = false)
    private Boolean isWithdrawn; // Verifier si le rerait a été fait

    @ManyToOne
    @JoinColumn(name = "customer_id")
    private Customer customer;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @OneToMany(
            mappedBy = "card",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY
    )
    @NotAudited
    private List<Deposit> deposits = new ArrayList<>();

    public Card(){}

    public Card(String number, Integer maxDeposit, Integer maxSpaceRemove, BigDecimal authorizedTotal, BigDecimal amount, BigDecimal firstDeposit, BigDecimal amountTotal, BigDecimal withdrawnTotal, LocalDate startDate, LocalDateTime endDate, LocalDateTime withdrawnDate, LocalDateTime passageDate, Boolean isClosed, Boolean isFinished, Boolean isWithdrawn, Customer customer, User user, List<Deposit> deposits) {
        this.number = number;
        this.maxDeposit = maxDeposit;
        this.maxSpaceRemove = maxSpaceRemove;
        this.authorizedTotal = authorizedTotal;
        this.amount = amount;
        this.firstDeposit = firstDeposit;
        this.amountTotal = amountTotal;
        this.withdrawnTotal = withdrawnTotal;
        this.startDate = startDate;
        this.endDate = endDate;
        this.withdrawnDate = withdrawnDate;
        this.passageDate = passageDate;
        this.isClosed = isClosed;
        this.isFinished = isFinished;
        this.isWithdrawn = isWithdrawn;
        this.customer = customer;
        this.user = user;
        this.deposits = deposits;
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

    public BigDecimal getAuthorizedTotal() {
        return authorizedTotal;
    }

    public void setAuthorizedTotal(BigDecimal authorizedTotal) {
        this.authorizedTotal = authorizedTotal;
    }

    public BigDecimal getAmountTotal() {
        return amountTotal;
    }

    public void setAmountTotal(BigDecimal amountTotal) {
        this.amountTotal = amountTotal;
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

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public List<Deposit> getDeposits() {
        return deposits;
    }

    public void setDeposits(List<Deposit> deposits) {
        this.deposits = deposits;
    }

    @PrePersist
    protected void onCreate() {
        if (publicId == null) {
            publicId = UUID.randomUUID();
        }

        if (startDate == null) {
            startDate = LocalDate.now();
        }

        if (isClosed == null) {
            isClosed = false;
        }

        if (isFinished == null) {
            isFinished = false;
        }

        if (isWithdrawn == null) {
            isWithdrawn = false;
        }

        if (amountTotal == null) {
            amountTotal = BigDecimal.ZERO;
        }

        if (withdrawnTotal == null ) {
            withdrawnTotal = BigDecimal.ZERO;
        }
    }
}
