package com.group.save.controller;

import com.group.save.dto.*;
import com.group.save.enums.LoanRequestStatus;
import com.group.save.services.CustomUserDetails;
import com.group.save.services.LoanRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loan-requests")
public class LoanRequestRestController {

    private final LoanRequestService loanRequestService;

    public LoanRequestRestController(
            LoanRequestService loanRequestService
    ) {
        this.loanRequestService = loanRequestService;
    }

    /**
     * Le client crée une demande de prêt.
     */
    @PostMapping("/public")
    @ResponseStatus(HttpStatus.CREATED)
    public LoanRequestResponseDto create(
            @Valid @RequestBody LoanRequestCreateDto dto
    ) {

        return loanRequestService.createLoanRequest(dto);
    }

    /**
     * Récupérer toutes les demandes.
     */
    @GetMapping
    public List<LoanRequestResponseDto> getAll() {

        return loanRequestService.getAll();
    }

    /**
     * Compter le nombre de requêtes de chaque user
     */
    @GetMapping("/count-loans-customer")
    public ResponseEntity<List<CustomerLoanRequestCountDto>> countLoanRequestsByCustomer() {

        return ResponseEntity.ok(loanRequestService.countLoanRequestsByCustomer());
    }

    /**
     * Récupérer une demande par son publicId.
     */
    @GetMapping("/id/{id}")
    public LoanRequestResponseDto getByPId(
            @PathVariable Long id
    ) {

        return loanRequestService.getById(id);
    }

    /**
     * Récupérer une demande par son publicId.
     */
    @GetMapping("/{publicId}")
    public LoanRequestResponseDto getByPublicId(
            @PathVariable UUID publicId
    ) {

        return loanRequestService.getByPublicId(publicId);
    }

    /**
     * Récupérer les demandes d'un client.
     */
    @GetMapping("/public/customer/{customerId}")
    public List<LoanRequestResponseDto> getByUser(
            @PathVariable Long customerId
    ) {

        return loanRequestService.getByCustomer(customerId);
    }

    /**
     * Récupérer les demandes par statut.
     */
    @GetMapping("/status/{status}")
    public List<LoanRequestResponseDto> getByStatus(
            @PathVariable LoanRequestStatus status
    ) {

        return loanRequestService.getByStatus(status);
    }

    /**
     * Récupérer les demandes par statut.
     */
    @GetMapping("/customer/status")
    public ResponseEntity<Long> countByCustomerAndStatus(
            @RequestParam Long userId
    ) {
        Long count = loanRequestService.countByCustomerAndStatus(userId);
        return ResponseEntity.ok(count);
    }

    /**
     * Statut de la requête.
     */
    @GetMapping("/status-request")
    public void processLoanRequestStatus(
            @RequestParam LoanRequestStatus status,
            @RequestParam UUID publicId,
            Authentication authentication
    ){
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        loanRequestService.processLoanRequestStatus(status, user.getUser().getId(), publicId);
    }

    /**
     * Annuler la requête.
     */
    @GetMapping("/public/cancel-request/{publicId}")
    public void cancelLoanRequestStatus(
            @PathVariable UUID publicId
    ){
        loanRequestService.cancelLoanRequestStatus(publicId);
    }

    /**
     * L'admin traite une demande.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN')")
    @PutMapping("/{publicId}/process")
    public LoanRequestResponseDto process(
            @PathVariable UUID publicId,
            @Valid @RequestBody LoanRequestProcessDto dto,
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return loanRequestService.processLoanRequest(
                dto,
                user.getUser().getId(),
                publicId
        );
    }

    @GetMapping("/status/year")
    public List<LoanRequestResponseDto> getByStatusAndYear(
            @RequestParam LoanRequestStatus status,
            @RequestParam int year
    ) {

        return loanRequestService.getByStatusAndYear(
                status,
                year
        );
    }

    /**
     * Retourne tous les mois situés entre la date
     * de début et la date de fin du prêt.
     */
    @GetMapping("/months/{id}")
    public List<YearMonth> getLoanRequestMonths(
            @PathVariable Long id
    ) {

        return loanRequestService.getLoanRequestMonths(
                id
        );
    }

    /**
     * Retourne toutes les demandes de prêt acceptées.
     */
    @GetMapping("/accepted")
    public List<LoanRequestResponseDto> getAcceptedLoanRequests() {

        return loanRequestService.getAcceptedLoanRequests();
    }

    @GetMapping("/public/can-request/{customerId}")
    public ResponseEntity<Boolean> canCustomerRequestLoan(
            @PathVariable Long customerId
    ) {
        return ResponseEntity.ok(
                loanRequestService.canCustomerRequestLoan(customerId)
        );
    }

    @GetMapping("/statistics/by-year")
    public ResponseEntity<List<LoanRequestYearCountDto>> countLoanRequestByYear() {

        return ResponseEntity.ok(
                loanRequestService.countLoanRequestByYear()
        );
    }

    /**
     * Statistiques.
     */
    @GetMapping("/statistics")
    public ResponseEntity<LoanRequestStatisticsDto> getStatistics() {
        return ResponseEntity.ok(
                loanRequestService.getStatistics()
        );
    }

    /**
     * Générer le contrat PDF.
     */
    @GetMapping("/loan-request-pdf/{loanRequestPublicId}")
    public ResponseEntity<byte[]> exportPdf(
            @PathVariable UUID loanRequestPublicId
    ) throws Exception {

        byte[] pdf = loanRequestService.exportPdf(loanRequestPublicId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=bulletin.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);

    }

    @GetMapping("/public/count-request/{customerId}")
    public ResponseEntity<Long> countLoanRequestByCustomerAndStatus(
            @PathVariable Long customerId
    ) {
        return ResponseEntity.ok(
                loanRequestService.countLoanRequestByCustomerAndStatus(customerId)
        );
    }
    /**
     * Générer le contrat PDF.
     */
    @GetMapping("/public/loan-request-pdf/{loanRequestPublicId}")
    public ResponseEntity<byte[]> exportCustomerPdf(
            @PathVariable UUID loanRequestPublicId
    ) throws Exception {

        byte[] pdf = loanRequestService.exportPdf(loanRequestPublicId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=bulletin.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);

    }

    /**
     * Supprimer une demande
     */
    @DeleteMapping("/{publicId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID publicId
    ) {

        loanRequestService.deleteLoanRequest(publicId);

        return ResponseEntity.noContent().build();
    }
}