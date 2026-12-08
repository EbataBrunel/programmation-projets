package com.group.save.dto;

import com.group.save.enums.ReportType;

import java.time.LocalDate;

public class ReportRequestDto {

    private ReportType reportType;

    private String summary;

    private LocalDate date;

    private Long userId;

    ReportRequestDto(){}

    public ReportType getReportType() {
        return reportType;
    }

    public void setReportType(ReportType reportType) {
        this.reportType = reportType;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }
}
