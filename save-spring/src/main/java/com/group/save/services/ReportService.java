package com.group.save.services;

import com.group.save.dto.ReportRequestDto;
import com.group.save.dto.ReportResponseDto;
import com.group.save.dto.UserReportCountDto;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public interface ReportService {

    // CREATE
    ReportResponseDto createReport(ReportRequestDto dto, Long userId);

    // READ
    List<ReportResponseDto> getAllReports();

    // GET
    List<UserReportCountDto> getReportsGroupedByUser();

    // GET
    List<ReportResponseDto> getReportsByUser(Long userId);

    // GET
    ReportResponseDto getReportByPublicId(UUID publicId);

    // GET
    List<ReportResponseDto> getReportsByDate(LocalDate date);

    // GET
    List<ReportResponseDto> getReportsByDateAndUser(LocalDate date, Long userId);

    // UPDATE
    ReportResponseDto updateReport(UUID publicId, ReportRequestDto dto, Long userId);

    // DELETE
    void deleteReport(UUID publicId);
}
