package com.group.save.dto;

import java.util.UUID;

public class SettingResponseDto {
    private UUID publicId;
    private String nameApp;
    private String nameDev;
    private String version;
    private String theme;
    private String menuTheme;
    private String textColor;
    private String bodyTheme;
    private String headTheme;
    private String footTheme;
    private String currency;
    private String address;
    private String email;
    private String phone;
    private String logo;
    private Integer width;
    private Integer height;
    private Integer maxDeposit;
    private Integer maxSpaceRemove;

    public SettingResponseDto(){}

    public SettingResponseDto(UUID publicId, String nameApp, String nameDev, String version, String theme, String menuTheme, String textColor, String bodyTheme, String headTheme, String footTheme, String currency, String address, String email, String phone, String logo, Integer width, Integer height, Integer maxDeposit, Integer maxSpaceRemove) {
        this.publicId = publicId;
        this.nameApp = nameApp;
        this.nameDev = nameDev;
        this.version = version;
        this.theme = theme;
        this.menuTheme = menuTheme;
        this.textColor = textColor;
        this.bodyTheme = bodyTheme;
        this.headTheme = headTheme;
        this.footTheme = footTheme;
        this.currency = currency;
        this.address = address;
        this.email = email;
        this.phone = phone;
        this.logo = logo;
        this.width = width;
        this.height = height;
        this.maxDeposit = maxDeposit;
        this.maxSpaceRemove = maxSpaceRemove;
    }

    public UUID getPublicId() {
        return publicId;
    }

    public void setPublicId(UUID publicId) {
        this.publicId = publicId;
    }

    public String getNameApp() {
        return nameApp;
    }

    public void setNameApp(String nameApp) {
        this.nameApp = nameApp;
    }

    public String getNameDev() {
        return nameDev;
    }

    public void setNameDev(String nameDev) {
        this.nameDev = nameDev;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public String getTheme() {
        return theme;
    }

    public void setTheme(String theme) {
        this.theme = theme;
    }

    public String getMenuTheme() {
        return menuTheme;
    }

    public void setMenuTheme(String menuTheme) {
        this.menuTheme = menuTheme;
    }

    public String getTextColor() {
        return textColor;
    }

    public void setTextColor(String textColor) {
        this.textColor = textColor;
    }

    public String getBodyTheme() {
        return bodyTheme;
    }

    public void setBodyTheme(String bodyTheme) {
        this.bodyTheme = bodyTheme;
    }

    public String getHeadTheme() {
        return headTheme;
    }

    public void setHeadTheme(String headTheme) {
        this.headTheme = headTheme;
    }

    public String getFootTheme() {
        return footTheme;
    }

    public void setFootTheme(String footTheme) {
        this.footTheme = footTheme;
    }

    public String getCurrency() {
        return currency;
    }

    public void setCurrency(String currency) {
        this.currency = currency;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getLogo() {
        return logo;
    }

    public void setLogo(String logo) {
        this.logo = logo;
    }

    public Integer getWidth() {
        return width;
    }

    public void setWidth(Integer width) {
        this.width = width;
    }

    public Integer getHeight() {
        return height;
    }

    public void setHeight(Integer height) {
        this.height = height;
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
}
