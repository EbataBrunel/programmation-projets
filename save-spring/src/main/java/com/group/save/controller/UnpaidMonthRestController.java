package com.group.save.controller;

import com.group.save.dto.UnPaidMonthRequestDto;
import com.group.save.dto.UnpaidMonthCountDto;
import com.group.save.dto.UnpaidMonthResponseDto;
import com.group.save.dto.UserUnpaidMonthCountDto;
import com.group.save.services.CustomUserDetails;
import com.group.save.services.UnpaidMonthService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/unpaid-months")
public class UnpaidMonthRestController {

    private final UnpaidMonthService unpaidMonthService;

    public UnpaidMonthRestController(UnpaidMonthService unpaidMonthService) {
        this.unpaidMonthService = unpaidMonthService;
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UnpaidMonthResponseDto create(
            @RequestBody UnPaidMonthRequestDto dto,
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();

        return unpaidMonthService.createUnpaidMonth(dto, user.getUser().getId());
    }

    @GetMapping
    public List<UnpaidMonthResponseDto> getAll() {
        return unpaidMonthService.getAll();
    }

    @GetMapping("/{publicId}")
    public UnpaidMonthResponseDto getByPublicId(
            @PathVariable UUID publicId
    ) {
        return unpaidMonthService.getByPublicId(publicId);
    }

    @GetMapping("/user/{userPublicId}")
    public List<UnpaidMonthResponseDto> getByUser(
            @PathVariable UUID userPublicId
    ) {
        return unpaidMonthService.getByUser(userPublicId);
    }

    @GetMapping("/month/{month}")
    public List<UnpaidMonthResponseDto> getByMonth(
            @PathVariable YearMonth month
    ) {
        return unpaidMonthService.getByMonth(month);
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @PutMapping("/{publicId}")
    public UnpaidMonthResponseDto update(
            @PathVariable UUID publicId,
            @RequestBody UnPaidMonthRequestDto dto,
            Authentication authentication
    ) {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return unpaidMonthService.updateUnpaidMonth(dto, user.getUser().getId(), publicId);
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    @DeleteMapping("/{publicId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(
            @PathVariable UUID publicId
    ) {
        unpaidMonthService.deleteUnpaidMonth(publicId);
    }

    /**
     * Compter le nombre de mois impayés de chaque user
     */
    @GetMapping("/unpaid-by-user")
    public ResponseEntity<List<UserUnpaidMonthCountDto>> countContractsByUser() {

        return ResponseEntity.ok(unpaidMonthService.countUnpaidMonthsByUser());
    }

    /**
     * Compter le de non-rémunérés par mois
     */
    @GetMapping("/count-by-month")
    public List<UnpaidMonthCountDto> countByMonth() {
        return unpaidMonthService.countUnpaidMonthsByMonth();
    }
}