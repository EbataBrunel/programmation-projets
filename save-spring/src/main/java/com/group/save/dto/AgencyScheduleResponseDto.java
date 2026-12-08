package com.group.save.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class AgencyScheduleResponseDto {

    private Long id;

    private UUID publicId;


    private LocalDate date;

    private LocalTime startTime;

    private LocalTime endTime;

    private Long userId;

    private String userLastName;

    private String userFirstName;

    public AgencyScheduleResponseDto(){}

    public AgencyScheduleResponseDto(Long id, UUID publicId, LocalDate date, LocalTime startTime, LocalTime endTime, Long userId, String userLastName, String userFirstName) {
        this.id = id;
        this.publicId = publicId;
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.userId = userId;
        this.userLastName = userLastName;
        this.userFirstName = userFirstName;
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

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(LocalTime startTime) {
        this.startTime = startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public void setEndTime(LocalTime endTime) {
        this.endTime = endTime;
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
}
