package com.group.save.controller;

import com.group.save.dto.*;
import com.group.save.services.CustomUserDetails;
import com.group.save.services.CustomerService;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/customers")
public class CustomerRestController {

    private final CustomerService customerService;

    public CustomerRestController(CustomerService customerService) {
        this.customerService = customerService;
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN', 'CUSTOMER')")
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CustomerResponseDto> create(
            @RequestPart("data") CustomerRequestDto dto,
            @RequestParam(value = "photo", required = false) MultipartFile photoFile,
            Authentication authentication
    ) throws IOException {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(customerService.createCustomer(dto, user.getUser().getId(), photoFile));
    }

    // Récupérer tous les clients
    @GetMapping
    public ResponseEntity<List<CustomerResponseDto>> getAll() {
        return ResponseEntity.ok(customerService.getAllCustomers());
    }

    // Récupérer un client par publicId
    @GetMapping("/{publicId}")
    public ResponseEntity<CustomerResponseDto> getOne(
            @PathVariable UUID publicId
    ) {
        return ResponseEntity.ok(customerService.getCustomerByPublicId(publicId));
    }

    // Récupérer tous les clients
    @GetMapping("/advisor")
    public ResponseEntity<List<CustomerResponseDto>> getCustomersByAdvisorId(
            Authentication  authentication
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(customerService.getCustomerByAdvisor(user.getUser().getId()));
    }

    // Récupérer un client par téléphone
    @GetMapping("/by-phone/{phone}")
    public ResponseEntity<CustomerResponseDto> getCustomerByPhone(
            @PathVariable String phone
    ) {
        return ResponseEntity.ok(customerService.getCustomerByPhone(phone));
    }

    @GetMapping("/count-by-gender")
    public ResponseEntity<List<GenderCountDto>> countCustomersByGender() {
        return ResponseEntity.ok(
                customerService.countCustomersByGender()
        );
    }

    @PostMapping("/customer-login")
    public ResponseEntity<CustomerResponseDto> login(
            @RequestBody LoginRequest request
    ) {
        return ResponseEntity.ok(customerService.connexion(request));
    }

    @GetMapping("/reset-password/{publicId}")
    public ResponseEntity<Void> resetPassword(
            @PathVariable UUID publicId
    ){
        customerService.resetPassword(publicId);
        return ResponseEntity.noContent().build();
    }


    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN')")
    @PutMapping("/update-advise/{publicId}")
    public ResponseEntity<CustomerResponseDto> updateAdvise(
            @RequestBody CustomerAdviseDto dto,
            @PathVariable UUID publicId
    ) {
        return ResponseEntity.ok(customerService.updateAdvise(dto, publicId));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'SUPADMIN')")
    // Modifier un bénéficiaire
    @PatchMapping(value="/{publicId}", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CustomerResponseDto> update(
            @PathVariable UUID publicId,
            @RequestPart("data") CustomerRequestDto dto,
            @RequestParam(value = "photo", required = false) MultipartFile photoFile,
            Authentication authentication
    ) throws IOException {

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        return ResponseEntity.ok(customerService.updateCustomer(publicId, dto, user.getUser().getId(), photoFile));
    }

    @PreAuthorize("hasAnyRole('SUPADMIN')")
    // Supprimer un client
    @DeleteMapping("/{publicId}")
    public ResponseEntity<Void> delete(
            @PathVariable UUID publicId
    ) {
        customerService.deleteCustomer(publicId);
        return ResponseEntity.noContent().build();
    }

    @PatchMapping("/change-password/{publicId}")
    public ResponseEntity<Void> changePassword(
            @PathVariable UUID publicId,
            @RequestBody ChangePasswordRequest request
    ) {
        customerService.updatePassword(publicId, request);

        return ResponseEntity.noContent().build();
    }

    @PostMapping("/exists-password/{customerPublicId}")
    public ResponseEntity<Boolean> existsPassword(
            @PathVariable UUID customerPublicId,
            @RequestBody PasswordRequestDto dto
    ) {

        boolean exists = customerService.existsPassword(dto, customerPublicId);

        return ResponseEntity.ok(exists);
    }

    @PutMapping("/update-enabled/{publicId}")
    public ResponseEntity<CustomerResponseDto> updateUserEnabled(@PathVariable UUID publicId){
        return ResponseEntity.ok(customerService.updateEnabled(publicId));
    }
}
