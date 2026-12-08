package com.group.save.dto;

import com.group.save.enums.Gender;

import java.time.LocalDate;

public class CustomerRequestDto {
    private String firstName;
    private String lastName;
    private LocalDate dateBirth;
    private Gender gender;
    private String phone;
    private String address;
    private String country;
    private String city;
    private String borough;
    private String profession;
    private String photo;
    private String password;

    public CustomerRequestDto(){}

    public CustomerRequestDto(String firstName, String lastName, LocalDate dateBirth, Gender gender, String phone, String address, String country, String city, String profession, String borough, String photo, String password) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.dateBirth = dateBirth;
        this.gender = gender;
        this.phone = phone;
        this.address = address;
        this.country = country;
        this.city = city;
        this.profession = profession;
        this.borough = borough;
        this.photo = photo;
        this.password = password;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public LocalDate getDateBirth() {
        return dateBirth;
    }

    public void setDateBirth(LocalDate dateBirth) {
        this.dateBirth = dateBirth;
    }

    public Gender getGender() {
        return gender;
    }

    public void setGender(Gender gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getBorough() {
        return borough;
    }

    public void setBorough(String borough) {
        this.borough = borough;
    }

    public String getProfession() {
        return profession;
    }

    public void setProfession(String profession) {
        this.profession = profession;
    }

    public String getPhoto() {
        return photo;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

}
