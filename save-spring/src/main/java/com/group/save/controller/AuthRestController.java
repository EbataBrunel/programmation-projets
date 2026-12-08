package com.group.save.controller;

import com.group.save.config.JwtUtils;
import com.group.save.dto.*;
import com.group.save.repository.UserProfileRepository;
import com.group.save.services.CustomUserDetails;
import com.group.save.services.PasswordResetService;
import com.group.save.services.UserService;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@Transactional
public class AuthRestController {

    private final UserService userService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;
    private final UserProfileRepository userProfileRepository;
    private final PasswordResetService passwordResetService;

    public AuthRestController(UserService userService, AuthenticationManager authenticationManager, JwtUtils jwtUtils, UserProfileRepository userProfileRepository, PasswordResetService passwordResetService) {
        this.userService = userService;
        this.authenticationManager = authenticationManager;
        this.jwtUtils = jwtUtils;
        this.userProfileRepository = userProfileRepository;
        this.passwordResetService = passwordResetService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest dto) {

        return ResponseEntity.ok(userService.register(dto));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request) {
        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                request.getUsername(),
                                request.getPassword()
                        )
                );

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        String token = jwtUtils.generateToken(userDetails);

        LoginResponse response = new LoginResponse();
        response.setToken(token);
        response.setType("Bearer");
        response.setUsername(userDetails.getUsername());
        response.setRoles(
                userDetails.getAuthorities()
                            .stream()
                            .map(GrantedAuthority::getAuthority)
                            .toList()
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping("/exists/{username}")
    public ResponseEntity<Boolean> existenceUsername(
            @PathVariable String username) {

        boolean exists = userService.existenceUsernanme(username);

        return ResponseEntity.ok(exists);
    }

    @GetMapping("/me")
    public AuthResponse me(Authentication authentication) {

        CustomUserDetails userDetails =
                (CustomUserDetails) authentication.getPrincipal();

        return new AuthResponse(
                userDetails.getUser().getId(),
                userDetails.getUser().getPublicId(),
                userDetails.getUsername(),
                userDetails.getUser().getEmail(),
                userDetails.getAuthorities()
                        .stream()
                        .map(GrantedAuthority::getAuthority)
                        .toList()
        );
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<Void> forgotPassword(
            @Valid @RequestBody ForgotPasswordRequest request){

        passwordResetService.forgotPassword(request);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Void> resetPassword(
            @Valid @RequestBody ResetPasswordRequest request) {

        passwordResetService.resetPassword(request);

        return ResponseEntity.ok().build();
    }

    @PutMapping("/change-password")
    public ResponseEntity<?> changePassword(
            Authentication authentication,
            @RequestBody ChangePasswordRequest request) {

        passwordResetService.changePassword(authentication.getName(), request);

        return ResponseEntity.ok("Mot de passe modifié avec succès");
    }

    @PostMapping("/exists-password")
    public ResponseEntity<Boolean> existsPassword(
            Authentication authentication,
            @RequestBody PasswordRequestDto dto
    ) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new RuntimeException("Utilisateur non authentifié");
        }

        CustomUserDetails user = (CustomUserDetails) authentication.getPrincipal();
        boolean exists = passwordResetService.existsPassword(dto, user.getUser().getId());

        return ResponseEntity.ok(exists);
    }
}

