package com.group.save.controller;


import com.group.save.dto.*;
import com.group.save.enums.CashBoxNature;
import com.group.save.enums.CashBoxType;
import com.group.save.services.CustomUserDetails;
import com.group.save.services.CashBoxService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/cash-boxes")
public class CashBoxRestController {

    private final CashBoxService cashBoxService;

    public CashBoxRestController(CashBoxService cashBoxService) {
        this.cashBoxService = cashBoxService;
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN')")
    @PostMapping
    public ResponseEntity<CashBoxResponseDto> create(
            @RequestBody CashBoxRequestDto dto,
            Authentication authentication
    ){
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(cashBoxService.createCashBox(dto, user.getUser().getId()));
    }

    // Récupérer toutes les caisses
    @GetMapping
    public ResponseEntity<List<CashBoxResponseDto>> getAll() {
        return ResponseEntity.ok(cashBoxService.getAllCashBox());
    }

    // Récupérer une caisse par publicId
    @GetMapping("/{publicId}")
    public ResponseEntity<CashBoxResponseDto> getOne(
            @PathVariable UUID publicId
    ) {
        return ResponseEntity.ok(cashBoxService.getCashBoxByPublicId(publicId));
    }

    @GetMapping("/cash-by-nature/{cashBoxNature}")
    public ResponseEntity<List<CashBoxResponseDto>> getCashBoxesNatureByNature(
            @PathVariable CashBoxNature cashBoxNature
    ) {
        return ResponseEntity.ok(cashBoxService.getCashBoxesByNature(cashBoxNature));
    }

    @GetMapping("/recipe-cash")
    public ResponseEntity<RecipeCashBoxDto> getRecipeCashBox() {
        return ResponseEntity.ok(
                cashBoxService.calculateRecipeCashBox()
        );
    }

    @GetMapping("/cash-box-total")
    public ResponseEntity<BigDecimal> getCashBoxTotal() {
        BigDecimal total = cashBoxService.cashBoxTotal();

        return ResponseEntity.ok(total);
    }

    @GetMapping("/register-net-total")
    public ResponseEntity<BigDecimal> getRegisterNetTotal() {
        BigDecimal total = cashBoxService.registerNetTotal();

        return ResponseEntity.ok(total);
    }

    @GetMapping("/bank-total")
    public ResponseEntity<BigDecimal> getBankTotal() {
        BigDecimal total = cashBoxService.totalBank();

        return ResponseEntity.ok(total);
    }

    @GetMapping("/count-type")
    public ResponseEntity<List<CashBoxTypeCountDto>> countCashBoxType() {

        return ResponseEntity.ok(cashBoxService.getCountCashBoxType());
    }

    @GetMapping("/count-nature/{cashBoxType}")
    public ResponseEntity<List<CashBoxNatureCountDto>> countCashBoxNature(
            @PathVariable CashBoxType cashBoxType
    ) {
        return ResponseEntity.ok(cashBoxService.getCountCashBoxNature(cashBoxType));
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @PatchMapping("/{publicId}")
    public ResponseEntity<CashBoxResponseDto> update(
            @PathVariable UUID publicId,
            @RequestBody CashBoxRequestDto dto,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(cashBoxService.updateCashBox(publicId, dto, user.getUser().getId()));
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    // Supprimer une caisse
    @DeleteMapping("/{publicId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID publicId
    ) {
        cashBoxService.deleteCashBox(publicId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @GetMapping("/history")
    public ResponseEntity<List<CashBoxHistoryResponseDto>> getAllHistory() {
        return ResponseEntity.ok(cashBoxService.getAllHistory());
    }
    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @GetMapping("/{publicId}/history")
    public ResponseEntity<List<CashBoxHistoryResponseDto>> getHistory(
            @PathVariable UUID publicId) {
        return ResponseEntity.ok(cashBoxService.getHistory(publicId));
    }

}
