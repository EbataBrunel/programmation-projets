package com.group.save.dto;

public class PasswordRequestDto {

    private String password;

    public PasswordRequestDto() {
    }

    public PasswordRequestDto(String password) {
        this.password = password;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}