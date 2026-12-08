package com.group.save.dto;

import java.time.LocalDate;
import java.time.LocalTime;

public class AgencyScheduleRequestDto {

    private LocalDate date;

    private LocalTime startTime;

    private LocalTime endTime;

    private Long userId;

    public AgencyScheduleRequestDto(LocalDate date, LocalTime startTime, LocalTime endTime, Long userId) {
        this.date = date;
        this.startTime = startTime;
        this.endTime = endTime;
        this.userId = userId;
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
}
