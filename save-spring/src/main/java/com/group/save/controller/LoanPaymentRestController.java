package com.group.save.controller;

import com.group.save.dto.*;
import com.group.save.services.CustomUserDetails;
import com.group.save.services.LoanPaymentService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/loan-payments")
public class LoanPaymentRestController {

    private final LoanPaymentService loanPaymentService;

    public LoanPaymentRestController(LoanPaymentService loanPaymentService) {
        this.loanPaymentService = loanPaymentService;
    }

    /**
     * Créer une demande de remboursement mensuel.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN', 'CUSTOMER')")
    @PostMapping
    public ResponseEntity<LoanPaymentResponseDto> create(
            @Valid @RequestBody LoanPaymentRequestDto dto,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return ResponseEntity.ok(loanPaymentService.createLoanPayment(dto, user.getUser().getId()));
    }

    /**
     * Récupérer tous les payments de prêts.
     */
    @GetMapping
    public List<LoanPaymentResponseDto> getAll() {

        return loanPaymentService.getAll();
    }

    /**
     * Récupérer un remboursement par son identifiant public.
     */
    @GetMapping("/{publicId}")
    public ResponseEntity<LoanPaymentResponseDto> findByPublicId(
            @PathVariable UUID publicId
    ) {
        return ResponseEntity.ok(
                loanPaymentService.findByPublicId(publicId)
        );
    }

    /**
     * Récupérer tous les remboursements d'un prêt.
     */
    @GetMapping("/loan/{loanRequestId}")
    public ResponseEntity<List<LoanPaymentResponseDto>> findByLoanRequest(
            @PathVariable Long loanRequestId
    ) {
        return ResponseEntity.ok(
                loanPaymentService.findByLoanRequest(loanRequestId)
        );
    }

    /**
     * Récupérer tous les remboursements d'un prêt.
     */
    @GetMapping("/public/loan/{loanRequestId}")
    public ResponseEntity<List<LoanPaymentResponseDto>> findByLoanRequestCustomer(
            @PathVariable Long loanRequestId
    ) {
        return ResponseEntity.ok(
                loanPaymentService.findByLoanRequest(loanRequestId)
        );
    }


    /**
     * Modifier un paiement
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN')")
    @PutMapping("/{publicId}")
    public ResponseEntity<LoanPaymentResponseDto> update(
            @PathVariable UUID publicId,
            @RequestBody LoanPaymentRequestDto dto,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(loanPaymentService.updateLoanPayment(dto, publicId, user.getUser().getId()));
    }

    /**
     * Supprimer un remboursement.
     */
    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @DeleteMapping("/{publicId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID publicId,
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        loanPaymentService.deleteLoanPayment(publicId, user.getUser().getId());
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/count-by-loan")
    public ResponseEntity<List<LoanPaymentCountDto>> countByLoanRequest() {
        return ResponseEntity.ok(
                loanPaymentService.getCountLoanPaymentByLoanRequest()
        );
    }

    /**
     * Traiter un remboursement.
     */
    @PatchMapping("/process/{publicId}")
    public ResponseEntity<LoanPaymentResponseDto> process(
            @PathVariable UUID publicId,
            @RequestParam Long adminId
    ) {
        return ResponseEntity.ok(
                loanPaymentService.process(publicId, adminId)
        );
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @GetMapping("/{publicId}/history")
    public ResponseEntity<List<LoanPaymentHistoryResponseDto>> getHistory(
            @PathVariable UUID publicId) {
        return ResponseEntity.ok(loanPaymentService.getHistory(publicId));
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @GetMapping("/history")
    public ResponseEntity<List<LoanPaymentHistoryResponseDto>> getAllHistory() {
        return ResponseEntity.ok(loanPaymentService.getAllHistory());
    }
}
