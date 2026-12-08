package com.group.save.mapper;

import com.group.save.dto.ReportRequestDto;
import com.group.save.dto.ReportResponseDto;
import com.group.save.entity.Report;
import com.group.save.entity.User;
import org.springframework.stereotype.Component;

@Component
public class ReportMapper {

    public Report toEntity(ReportRequestDto dto, User user){

        Report report = new Report();

        report.setReportType(dto.getReportType());
        report.setSummary(dto.getSummary());
        report.setDate(dto.getDate());
        report.setUser(user);

        return report;
    }

    public ReportResponseDto toDto(Report report){

        ReportResponseDto dto = new ReportResponseDto();

        dto.setId(report.getId());
        dto.setPublicId(report.getPublicId());
        dto.setReportType(report.getReportType());
        dto.setSummary(report.getSummary());
        dto.setDate(report.getDate());
        dto.setCreatedAt(report.getCreatedAt());
        dto.setUserId(report.getUser().getId());
        dto.setUserLastName(report.getUser().getProfile().getLastName());
        dto.setUserFirstName(report.getUser().getProfile().getFirstName());

        return dto;
    }
}
