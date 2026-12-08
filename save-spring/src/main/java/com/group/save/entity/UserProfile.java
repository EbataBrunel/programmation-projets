package com.group.save.entity;

import com.group.save.enums.Gender;
import com.group.save.enums.Reason;
import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
public class UserProfile extends  Person{

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;

    public UserProfile(){
        super();
    }

    public UserProfile(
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
            User user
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
                reason
        );
        this.user = user;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }
}