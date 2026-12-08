package com.group.save.controller;

import com.group.save.dto.*;
import com.group.save.entity.DepositHistory;
import com.group.save.services.DepositService;
import com.group.save.services.CustomUserDetails;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/deposits")
public class DepositRestController {
    private final DepositService depositService;

    public DepositRestController(DepositService depositService) {
        this.depositService = depositService;
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN', 'CUSTOMER')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DepositResponseDto> create(
            @RequestPart("data") DepositRequestDto dto,
            Authentication authentication
    ){
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(depositService.createDeposit(dto, user.getUser().getId()));
    }

    // Récupérer tous les depôts
    @GetMapping
    public ResponseEntity<List<DepositResponseDto>> getAll() {
        return ResponseEntity.ok(depositService.getAllDeposits());
    }

    // Récupérer un depôt par publicId
    @GetMapping("/{publicId}")
    public ResponseEntity<DepositResponseDto> getOne(
            @PathVariable UUID publicId
    ) {
        return ResponseEntity.ok(depositService.getDepositByPublicId(publicId));
    }

    // Récupérer tous les depôts d'une carte
    @GetMapping("/card/{publicId}")
    public ResponseEntity<List<DepositResponseDto>> getDepositByEvent(
            @PathVariable UUID publicId
    ) {

        return ResponseEntity.ok(depositService.getDepositsByCard(publicId));
    }

    @GetMapping("/customers/deposit-count")
    public ResponseEntity<List<CustomerDepositsCountDto>> getCountCardByCustomerWithDeposit() {
        return ResponseEntity.ok(depositService.countCardByCustomerWithDeposit());
    }

    @GetMapping("/count-deposits-by-card/{customerPublicId}")
    public ResponseEntity<List<DepositsByCardCountDto>> getCountDepositsByCardAndCustomer(
            @PathVariable UUID customerPublicId
    ) {
        return ResponseEntity.ok(depositService.countDepositsByCardAndCustomer(customerPublicId));
    }

    @GetMapping("/exports/pdf/{cardPublicId}")
    public ResponseEntity<byte[]> exportPdf(
            @PathVariable UUID cardPublicId
    ) throws Exception {

        byte[] pdf = depositService.exportPdf(cardPublicId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=contributions.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);

    }

    @GetMapping("/card/{cardId}/total")
    public ResponseEntity<BigDecimal> getEventTotal(
            @PathVariable Long eventId
    ) {
        BigDecimal total = depositService.calculateCardTotal(eventId);

        return ResponseEntity.ok(total);
    }

    @GetMapping("/count-deposits-by-customer")
    public List<DepositCountByCustomerDTO> countDepositsByCustomer() {
        return depositService.countDepositsByCustomer();
    }

    @GetMapping("/public/table/{publicId}")
    public ResponseEntity<List<TableDepositDto>> getTableDeposit(
            @PathVariable UUID publicId
    ) {

        return ResponseEntity.ok(depositService.getTableDeposit(publicId));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN')")
    // Modifier une carte
    @PatchMapping(value="/{publicId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<DepositResponseDto> update(
            @PathVariable UUID publicId,
            @RequestPart("data") DepositRequestDto dto,
            Authentication authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(depositService.updateDeposit(publicId, dto, user.getUser().getId()));
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    // Supprimer un depôt
    @DeleteMapping("/{publicId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID publicId
    ) {
        depositService.deleteDeposit(publicId);
        return ResponseEntity.noContent().build();
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @GetMapping("/{publicId}/history")
    public List<DepositHistoryResponseDto> getHistory(
            @PathVariable UUID publicId
    ) {
        return depositService.getHistory(
                        publicId
                );
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @GetMapping("/history")
    public List<DepositHistoryResponseDto> getAllHistory() {
        return depositService.getAllHistory();
    }

}
