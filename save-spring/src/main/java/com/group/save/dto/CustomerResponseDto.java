package com.group.save.dto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class CustomerResponseDto {

    private Long id;
    private UUID publicId;
    private String firstName;
    private String lastName;
    private LocalDate dateBirth;
    private String gender;
    private String phone;
    private String address;
    private String country;
    private String city;
    private String borough;
    private String profession;
    private String photo;
    private Boolean enabled;
    private String password;
    private Long userId;
    private String userLastName;
    private String userFirstName;

    private Long adviseId;
    private String adviseLastName;
    private String adviseFirstName;
    private List<CardResponseDto> caards;

    public CustomerResponseDto(){}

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

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

    public Boolean getEnabled() {
        return enabled;
    }

    public void setEnabled(Boolean enabled) {
        this.enabled = enabled;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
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

    public Long getAdviseId() {
        return adviseId;
    }

    public void setAdviseId(Long adviseId) {
        this.adviseId = adviseId;
    }

    public String getAdviseLastName() {
        return adviseLastName;
    }

    public void setAdviseLastName(String adviseLastName) {
        this.adviseLastName = adviseLastName;
    }

    public String getAdviseFirstName() {
        return adviseFirstName;
    }

    public void setAdviseFirstName(String adviseFirstName) {
        this.adviseFirstName = adviseFirstName;
    }

    public List<CardResponseDto> getCaards() {
        return caards;
    }

    public void setCaards(List<CardResponseDto> caards) {
        this.caards = caards;
    }
}
