package com.group.save.controller;

import com.group.save.dto.ContractRequestDto;
import com.group.save.dto.ContractResponseDto;
import com.group.save.dto.UserContractCountDto;
import com.group.save.dto.UserResponseDto;
import com.group.save.enums.ContractType;
import com.group.save.services.ContractService;
import com.group.save.services.CustomUserDetails;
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
@RequestMapping("/api/v1/contracts")
public class ContractRestController {

    private final ContractService contractService;

    public ContractRestController(ContractService contractService) {
        this.contractService = contractService;
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContractResponseDto create(
            @RequestBody ContractRequestDto dto,
            Authentication authentication
            ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return contractService.createContract(dto, user.getUser().getId());
    }

    @GetMapping
    public List<ContractResponseDto> getAll() {
        return contractService.getAll();
    }

    @GetMapping("/{publicId}")
    public ContractResponseDto getByPublicId(
            @PathVariable UUID publicId
    ) {
        return contractService.getByPublicId(publicId);
    }

    @GetMapping("/user/{userPublicId}")
    public List<ContractResponseDto> getByUser(
            @PathVariable UUID userPublicId
    ) {
        return contractService.getByUser(userPublicId);
    }

    @GetMapping("/type/{contractType}")
    public List<ContractResponseDto> getByContractType(
            @PathVariable ContractType contractType
    ) {
        return contractService.getByContractType(contractType);
    }

    @GetMapping("/{publicId}/months")
    public List<YearMonth> getContractMonths(
            @PathVariable UUID publicId
    ) {
        return contractService.getContractMonths(publicId);
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @PutMapping("/{publicId}")
    public ContractResponseDto update(
            @PathVariable UUID publicId,
            @RequestBody ContractRequestDto dto,
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return contractService.updateContract(dto, user.getUser().getId(), publicId);
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @DeleteMapping("/{publicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID publicId
    ) {
        contractService.deleteContract(publicId);
    }

    /**
     * Compter le nombre de contrat de chaque user
     */
    @GetMapping("/contracts-by-user")
    public ResponseEntity<List<UserContractCountDto>> countContractsByUser() {

        return ResponseEntity.ok(contractService.countContractsByUser());
    }

    /**
     * Recuperer le contrat d'un utilisateur par mois
     */
    @GetMapping("/user/month")
    public ContractResponseDto getContractByUserAndMonth(
            @RequestParam Long userId,
            @RequestParam YearMonth month
    ) {
        return contractService.getContractByUserAndMonth(userId, month);
    }

    /**
     * Vérifier si un utilisateur possède un contrat en cours.
     */
    @GetMapping("/user/active/{userId}")
    public ResponseEntity<Boolean> hasActiveContract(
            @PathVariable Long userId) {

        boolean active =
                contractService.hasActiveContract(userId);

        return ResponseEntity.ok(active);
    }

    /**
     * Récupérer tous les utilisateurs ayant un contrat en cours.
     */
    @GetMapping("/users/active")
    public ResponseEntity<List<UserResponseDto>> getUsersWithActiveContract() {

        List<UserResponseDto> users = contractService.findUsersWithActiveContract();

        return ResponseEntity.ok(users);
    }

    /**
     * Générer le contrat PDF.
     */
    @GetMapping("/contract-pdf/{contractPublicId}")
    public ResponseEntity<byte[]> exportPdf(
            @PathVariable UUID contractPublicId
    ) throws Exception {

        byte[] pdf = contractService.exportPdf(contractPublicId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=bulletin.pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);

    }
}