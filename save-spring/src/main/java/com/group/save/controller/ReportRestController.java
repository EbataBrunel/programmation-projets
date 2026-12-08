package com.group.save.controller;

import com.group.save.dto.*;
import com.group.save.services.CustomUserDetails;
import com.group.save.services.ReportService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reports")
public class ReportRestController {

    private final ReportService reportService;

    public ReportRestController(ReportService reportService) {
        this.reportService = reportService;
    }


    /**
     * Créer un rapport
     */
    @PostMapping
    public ResponseEntity<ReportResponseDto> create(
            @RequestBody ReportRequestDto dto,
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        ReportResponseDto response = reportService.createReport(dto, user.getUser().getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Modifier un rapport
     */
    @PutMapping("/{publicId}")
    public ResponseEntity<ReportResponseDto> update(
            @PathVariable UUID publicId,
            @RequestBody ReportRequestDto dto,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(reportService.updateReport(publicId, dto, user.getUser().getId())
        );
    }

    /**
     * Récupérer un rapport
     */
    @GetMapping("/{publicId}")
    public ResponseEntity<ReportResponseDto> findByPublicId(
            @PathVariable UUID publicId
    ) {

        return ResponseEntity.ok(
                reportService.getReportByPublicId(
                        publicId
                )
        );
    }

    /**
     * Récupérer tous rapport
     */
    @GetMapping
    public ResponseEntity<List<ReportResponseDto>> findAll() {

        return ResponseEntity.ok(
                reportService.getAllReports()
        );
    }

    /**
     * Récupérer les rapports d'un utilisateur
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ReportResponseDto>> findByUser(
            @PathVariable Long userId
    ) {

        return ResponseEntity.ok(
                reportService.getReportsByUser(userId)
        );
    }

    /**
     * Récupérer les rapport par date
     */
    @GetMapping("/report-by-date/{date}")
    public ResponseEntity<List<ReportResponseDto>> findAllByDate(
            @PathVariable LocalDate date
            ) {
        return ResponseEntity.ok(reportService.getReportsByDate(date));
    }

    /**
     * Récupérer les rapport par date
     */
    @GetMapping("/report-by-date-user/{date}")
    public ResponseEntity<List<ReportResponseDto>> findAllByDateAndUser(
            @PathVariable LocalDate date,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(reportService.getReportsByDateAndUser(date, user.getUser().getId()));
    }

    /**
     * Compter le nombre de rapport par user
     */
    @GetMapping("/grouped-by-user")
    public List<UserReportCountDto> getReportsGroupedByUser() {
        return reportService.getReportsGroupedByUser();
    }

    /**
     * Supprimer un rapport
     */
    @DeleteMapping("/{publicId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID publicId
    ) {

        reportService.deleteReport(publicId);

        return ResponseEntity.noContent().build();
    }
}
