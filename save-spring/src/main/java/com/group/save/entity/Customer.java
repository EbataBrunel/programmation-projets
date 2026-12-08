package com.group.save.entity;

import com.group.save.enums.Gender;
import com.group.save.enums.Reason;
import jakarta.persistence.*;
import org.hibernate.envers.Audited;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "customers")
@Audited
public class Customer extends Person{

    @Column(nullable = false)
    private Boolean enabled = true;

    private String password;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    @ManyToOne
    @JoinColumn(name = "advise_id")
    private User advise;

    @OneToMany(
            mappedBy = "customer",
            cascade = CascadeType.ALL,
            fetch = FetchType.LAZY
    )
    private List<Card> cards = new ArrayList<>();

    public Customer() {
        super();
    }

    public Customer(
            String firstName,
            String lastName,
            LocalDate dateBirth,
            Gender gender,
            String phone,
            String address,
            String country,
            String city,
            String borough,
            String profession,
            String photo,
            LocalDate registrationDate,
            Reason reason,
            Boolean enabled,
            String password,
            User user,
            User advise,
            List<Card> cards
    ) {
        super(
                firstName,
                lastName,
                dateBirth,
                gender,
                phone,
                address,
                country,
                city,
                borough,
                profession,
                photo,
                registrationDate,
                reason);
        this.enabled = enabled;
        this.password = password;
        this.user = user;
        this.advise = advise;
        this.cards = cards;
    }

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public String getPassword() {
        return password;
    }

    public User getUser() {
        return user;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public User getAdvise() {
        return advise;
    }

    public void setAdvise(User advise) {
        this.advise = advise;
    }

    public List<Card> getCards() {
        return cards;
    }

    public void setCards(List<Card> cards) {
        this.cards = cards;
    }

    @Override
    @PrePersist
    protected void onCreate() {
        super.onCreate();

        if (!enabled) {
            enabled = true;
        }
    }
}
