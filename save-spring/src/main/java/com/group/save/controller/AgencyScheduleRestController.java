package com.group.save.controller;

import com.group.save.dto.*;
import com.group.save.services.AgencyScheduleService;
import com.group.save.services.CustomUserDetails;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/agency-schedules")
public class AgencyScheduleRestController {

    private final AgencyScheduleService agencyScheduleService;

    public AgencyScheduleRestController(AgencyScheduleService agencyScheduleService) {
        this.agencyScheduleService = agencyScheduleService;
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN')")
    @PostMapping
    public ResponseEntity<AgencyScheduleResponseDto> create(
            @RequestBody AgencyScheduleRequestDto dto,
            Authentication authentication
    ) throws IOException {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(agencyScheduleService.createAgencySchedule(dto, user.getUser().getId()));
    }

    // Récupérer tous les clients
    @GetMapping("/public")
    public ResponseEntity<List<AgencyScheduleResponseDto>> getAllAgencySchedulePublic() {
        return ResponseEntity.ok(agencyScheduleService.getAllAgencySchedules());
    }

    // Récupérer tous les calendriers
    @GetMapping
    public ResponseEntity<List<AgencyScheduleResponseDto>> getAll() {
        return ResponseEntity.ok(agencyScheduleService.getAllAgencySchedules());
    }

    // Récupérer un client par publicId
    @GetMapping("/{publicId}")
    public ResponseEntity<AgencyScheduleResponseDto> getOne(
            @PathVariable UUID publicId
    ) {
        return ResponseEntity.ok(agencyScheduleService.getAgencyScheduleByPublicId(publicId));
    }

    // Récupérer tous les clients
    @GetMapping("/public/from-tomorrow")
    public ResponseEntity<List<AgencyScheduleResponseDto>> getSchedulesFromTomorrow() {
        return ResponseEntity.ok(
                agencyScheduleService.getSchedulesFromTomorrow()
        );
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN')")
    @PutMapping("/{publicId}")
    // Modifier un calendrier de l'agence
    public ResponseEntity<AgencyScheduleResponseDto> update(
            @PathVariable UUID publicId,
            @RequestBody AgencyScheduleRequestDto dto,
            Authentication authentication
    ) throws IOException {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(agencyScheduleService.updateAgencySchedule(publicId, dto, user.getUser().getId()));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN')")
    // Supprimer un calendrier de l'agence
    @DeleteMapping("/{publicId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID publicId
    ) {
        agencyScheduleService.deleteAgencySchedule(publicId);
        return ResponseEntity.noContent().build();
    }

}
