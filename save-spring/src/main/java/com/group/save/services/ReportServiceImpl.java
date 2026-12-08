package com.group.save.services;

import com.group.save.dto.ReportRequestDto;
import com.group.save.dto.ReportResponseDto;
import com.group.save.dto.UserReportCountDto;
import com.group.save.entity.Report;
import com.group.save.entity.User;
import com.group.save.exception.BadRequestException;
import com.group.save.exception.ResourceNotFoundException;
import com.group.save.mapper.ReportMapper;
import com.group.save.repository.ReportRepository;
import com.group.save.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

@Service
public class ReportServiceImpl implements ReportService{

    private final ReportRepository reportRepository;
    private final UserRepository userRepository;
    private final ReportMapper reportMapper;

    public ReportServiceImpl(ReportRepository reportRepository, UserRepository userRepository, ReportMapper reportMapper) {
        this.reportRepository = reportRepository;
        this.userRepository = userRepository;

        this.reportMapper = reportMapper;
    }

    @Override
    public ReportResponseDto createReport(ReportRequestDto dto, Long userId) {

        validateReportRequest(dto, userId);

        User user = findUserById(userId);
        /* Verifier l'existence du rapport */
        existenceReport(dto);

        Report report = reportMapper.toEntity(dto, user);

        Report savedReport = reportRepository.save(report);

        return reportMapper.toDto(savedReport);
    }

    @Override
    public List<ReportResponseDto> getAllReports() {
        return reportRepository.findAll()
                .stream()
                .sorted(
                        Comparator.comparing(Report::getDate)
                )
                .map(reportMapper::toDto)
                .toList();
    }

    @Override
    public List<UserReportCountDto> getReportsGroupedByUser() {
        return reportRepository.findReportsGroupedByUser();
    }

    @Override
    public List<ReportResponseDto> getReportsByUser(Long userId) {
        return reportRepository.findByUserId(userId)
                .stream()
                .map(reportMapper::toDto)
                .toList();
    }

    @Override
    public ReportResponseDto getReportByPublicId(UUID publicId) {
        Report report = findReportByPublicId(publicId);
        return reportMapper.toDto(report);
    }

    @Override
    public List<ReportResponseDto> getReportsByDate(LocalDate date) {

        return reportRepository.findByDate(date)
                .stream()
                .map(reportMapper::toDto)
                .toList();
    }

    @Override
    public List<ReportResponseDto> getReportsByDateAndUser(LocalDate date, Long userId) {

        return reportRepository.findByDateAndUserId(date, userId)
                .stream()
                .map(reportMapper::toDto)
                .toList();
    }

    @Override
    public ReportResponseDto updateReport(UUID publicId, ReportRequestDto dto, Long userId) {

        validateReportRequest(dto, userId);

        User user = findUserById(userId);

        existenceReportNot(publicId, dto);

        Report report = findReportByPublicId(publicId);

        report.setDate(dto.getDate());
        report.setReportType(dto.getReportType());
        report.setSummary(dto.getSummary());
        //report.setUser(user);

        Report savedReport = reportRepository.save(report);

        return reportMapper.toDto(savedReport);
    }

    @Override
    public void deleteReport(UUID publicId) {
        Report report = findReportByPublicId(publicId);
        reportRepository.delete(report);
    }

    // ============================================================
    // Validation
    // ============================================================

    private void validateReportRequest(ReportRequestDto dto, Long userId) {

        if (dto == null) {
            throw new BadRequestException(
                    "Les données de la carte sont obligatoires."
            );
        }

        if (dto.getDate() == null) {
            throw new BadRequestException(
                    "La date est obligatoire."
            );
        }

        if (dto.getSummary() == null || dto.getSummary().isEmpty()) {
            throw new BadRequestException(
                    "L'heure du début est obligatoire."
            );
        }

        if (userId == null) {
            throw new BadRequestException(
                    "L'utilisateur est obligatoire."
            );
        }

    }

    // ============================================================
    // Recherche des entités
    // ============================================================

    private User findUserById(Long userId) {

        if (userId == null) {
            throw new BadRequestException(
                    "L'identifiant de l'utilisateur est obligatoire."
            );
        }

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Utilisateur introuvable."
                        )
                );
    }

    private Report findReportByPublicId(UUID publicId) {

        if (publicId == null) {
            throw new BadRequestException(
                    "Le rapport public est obligatoire."
            );
        }

        return reportRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Rapport introuvable."
                        )
                );
    }

    private void existenceReport(ReportRequestDto dto){

        if(reportRepository.existsByReportTypeAndDateAndUserId(
                dto.getReportType(), dto.getDate(), dto.getUserId()
        )){
            throw new BadRequestException(
                    "Un rapport avec les mêmes données existe déjà."
            );
        }
    }

    private void existenceReportNot(UUID publicId, ReportRequestDto dto){

        if(reportRepository.existsByReportTypeAndDateAndUserIdAndPublicIdNot(
                dto.getReportType(), dto.getDate(), dto.getUserId(), publicId
        )){
            throw new BadRequestException(
                    "Un rapport avec les mêmes données existe déjà."
            );
        }
    }

}
