package com.group.save.controller;


import com.group.save.dto.*;
import com.group.save.enums.SalaryPaymentStatus;
import com.group.save.services.CustomUserDetails;
import com.group.save.services.SalaryPaymentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/salary-payments")
public class SalaryPaymentRestController {

    private final SalaryPaymentService salaryPaymentService;

    public SalaryPaymentRestController(
            SalaryPaymentService salaryPaymentService
    ) {
        this.salaryPaymentService = salaryPaymentService;
    }

    /**
     * Créer un paiement de salaire
     */
    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @PostMapping
    public ResponseEntity<SalaryPaymentResponseDto> create(
            @RequestBody SalaryPaymentRequestDto dto,
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        SalaryPaymentResponseDto response = salaryPaymentService.create(dto, user.getUser().getId());

        return ResponseEntity.ok(response);
    }

    /**
     * Modifier un paiement
     */
    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @PutMapping("/{publicId}")
    public ResponseEntity<SalaryPaymentResponseDto> update(
            @PathVariable UUID publicId,
            @RequestBody SalaryPaymentRequestDto dto
    ) {

        return ResponseEntity.ok(salaryPaymentService.update(publicId, dto)
        );
    }

    /**
     * Récupérer un paiement
     */
    @GetMapping("/{publicId}")
    public ResponseEntity<SalaryPaymentResponseDto> findByPublicId(
            @PathVariable UUID publicId
    ) {

        return ResponseEntity.ok(
                salaryPaymentService.findByPublicId(
                        publicId
                )
        );
    }

    /**
     * Récupérer tous les paiements
     */
    @GetMapping
    public ResponseEntity<List<SalaryPaymentResponseDto>> findAll() {

        return ResponseEntity.ok(
                salaryPaymentService.findAll()
        );
    }

    /**
     * Récupérer les paiements d'un utilisateur
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<SalaryPaymentResponseDto>> findByUser(
            @PathVariable Long userId
    ) {

        return ResponseEntity.ok(
                salaryPaymentService.findByUser(userId)
        );
    }

    /**
     * Récupérer les paiements d'un utilisateur
     */
    @GetMapping("/user")
    public ResponseEntity<List<SalaryPaymentResponseDto>> findPaymentsByUser(
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(
                salaryPaymentService.findByUser(user.getUser().getId())
        );
    }

    /**
     * Récupérer les paiements d'un statut
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<List<SalaryPaymentResponseDto>> getPaymentsByStatus(
            @PathVariable SalaryPaymentStatus status
    ) {
        return ResponseEntity.ok(
                salaryPaymentService.getPaymentsByStatus(status)
        );
    }

    /**
     * Récupérer les paiements d'un mois
     */
    @GetMapping("/year/{year}")
    public ResponseEntity<List<SalaryPaymentResponseDto>> findAllByYear(
            @PathVariable int year
    ) {
        return ResponseEntity.ok( salaryPaymentService.findAllByYear(year));
    }

    /**
     * Récupérer les paiements d'un mois
     */
    @GetMapping("/month")
    public ResponseEntity<List<SalaryPaymentResponseDto>> findByMonth(
            @RequestParam int year,
            @RequestParam int month
    ) {

        if (month < 1 || month > 12) {
            return ResponseEntity.badRequest().build();
        }

        YearMonth yearMonth = YearMonth.of(year, month);

        return ResponseEntity.ok(
                salaryPaymentService.findByMonth(yearMonth)
        );
    }

    /**
     * Compter le nombre de paymenet de chaque user
     */
    @GetMapping("/payments-by-user")
    public ResponseEntity<List<UserPaymentCountDto>> countPaymentsByUser() {

        return ResponseEntity.ok(salaryPaymentService.countPaymentsByUser());
    }

    /**
     * Compter le nombre de paymenet par année
     */
    @GetMapping("/payments-by-year")
    public ResponseEntity<List<PaymentCountByYearDto>> countPaymentsByYear() {
        return ResponseEntity.ok(
                salaryPaymentService.countPaymentsByYear()
        );
    }

    /**
     * Calucler la somme de tous les paiements
     */
    @GetMapping("/total-net")
    public ResponseEntity<BigDecimal> sumAllNetAmount() {

        return ResponseEntity.ok(
                salaryPaymentService.sumAllNetAmount()
        );
    }

    /**
     * Calucler la somme de tous les paiements d'une année
     */
    @GetMapping("/total-net/year/{year}")
    public ResponseEntity<BigDecimal> sumNetAmountByYear(
            @PathVariable int year
    ) {

        return ResponseEntity.ok(
                salaryPaymentService.sumNetAmountByYear(year)
        );
    }

    /**
     * Calucler la somme de tous les paiements d'un mois d'une année
     */
    @GetMapping("/total-net/month")
    public ResponseEntity<BigDecimal> sumNetAmountByMonth(
            @RequestParam int year,
            @RequestParam int month
    ) {

        return ResponseEntity.ok(
                salaryPaymentService.sumNetAmountByMonth(year, month)
        );
    }

    /**
     * Modifier le statut de paiement
     */
    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @PatchMapping("/status")
    public ResponseEntity<Void> updateStatus(
            @RequestParam UUID publicId,
            @RequestParam SalaryPaymentStatus status
            ) {
        salaryPaymentService.updateStatus(
                publicId,
                status
        );

        return ResponseEntity.noContent().build();
    }

    /**
     * Retourne le nombre de paiements PENDING d'un utilisateur.
     */
    @GetMapping("/user/{userId}/pending/count")
    public ResponseEntity<Long> countPendingPaymentsUser(
            @PathVariable Long userId) {

        long count = salaryPaymentService.countPendingPaymentsUser(userId);

        return ResponseEntity.ok(count);
    }

    /**
     * Retourne le nombre de paiements PENDING d'un utilisateur.
     */
    @GetMapping("/user/pending/count")
    public ResponseEntity<Long> countPendingPayments() {

        long count = salaryPaymentService.countPendingPayments();

        return ResponseEntity.ok(count);
    }

    @GetMapping("/exports/pdf/{paymentPublicId}")
    public ResponseEntity<byte[]> exportPdf(
            @PathVariable UUID paymentPublicId
    ) throws Exception {

        byte[] pdf = salaryPaymentService.exportPdf(paymentPublicId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=bulletin.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);

    }

    /**
     * Supprimer un paiement
     */
    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @DeleteMapping("/{publicId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID publicId
    ) {

        salaryPaymentService.delete(publicId);

        return ResponseEntity.noContent().build();
    }

}