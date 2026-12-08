package com.group.save.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
        this.jwtAuthFilter = jwtAuthFilter;
    }

    // =========================================================
    // 1. SECURITY FILTER CHAIN
    // =========================================================

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http)
            throws Exception {

        http
                // Configuration générale
                .cors(cors -> {})
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

                        // =================================================
                        // 2. RESSOURCES PUBLIQUES
                        // =================================================

                        .requestMatchers(
                                "/uploads/**",
                                "/api/v1/auth/register",
                                "/api/v1/auth/login",
                                "/api/v1/auth/forgot-password",
                                "/api/v1/auth/reset-password",
                                "/api/v1/auth/exists/**",
                                "/api/v1/profiles/**",
                                "/api/v1/settings/**",
                                "/api/v1/regulations/public/**",
                                "/api/v1/customers/customer-login",
                                "/api/v1/customers/exists-password/**",
                                "/api/v1/cards/public/customer/closed-no-withdrawn/**",
                                "/api/v1/cards/public/customer-cards/closed/total/**",
                                "/api/v1/cards/public/customer-closed/**",
                                "/api/v1/cards/public/update-withdrawn/**",
                                "/api/v1/cards/public/customer/**",
                                "/api/v1/cards/public/passage-date/**",
                                "/api/v1/cards/public/total-to-withdraw/**",
                                "/api/v1/cards/public/update-closed/**",
                                "/api/v1/deposits/public/table/**",
                                "/api/v1/chats/public/customer/**",
                                "/api/v1/chats/public/customer/read/**",
                                "/api/v1/agency-schedules/public/from-tomorrow/**",
                                "/api/v1/loan-requests/public/**",
                                "/api/v1/loan-payments/public/**",
                                "/webhook/stripe"
                        ).permitAll()

                        // Création publique d'un contact
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/contacts"
                        ).permitAll()

                        // =================================================
                        // 3. ROUTES RÉSERVÉES AU SUPADMIN
                        // =================================================

                        // Suppressions
                        .requestMatchers(
                                HttpMethod.DELETE,
                                "/api/v1/users/**",
                                "/api/v1/cards/**",
                                "/api/v1/deposits/**",
                                "/api/v1/loan-payments/**",
                                "/api/v1/cash-boxes/**",
                                "/api/v1/customers/**",
                                "/api/v1/contracts/**",
                                "/api/v1/salary-payments/**",
                                "/api/v1/unpaid-months/**"
                        ).hasRole("SUPADMIN")

                        // Gestion des rôles utilisateurs
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/users/*/roles/**"
                        ).hasRole("SUPADMIN")

                        // Création de contrats
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/contracts"
                        ).hasRole("SUPADMIN")

                        // Modification des contrats
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/contracts/**"
                        ).hasRole("SUPADMIN")

                        // Création des paiements de salaire
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/salary-payments"
                        ).hasRole("SUPADMIN")

                        // Modification des paiements de salaire
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/salary-payments/**"
                        ).hasRole("SUPADMIN")

                        // Création des mois impayés
                        .requestMatchers(
                                HttpMethod.POST,
                                "/api/v1/unpaid-months"
                        ).hasRole("SUPADMIN")

                        // Modification des mois impayés
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/unpaid-months/**"
                        ).hasRole("SUPADMIN")

                        // Modification des cartes
                                // Fermeture d'une carte : ADMIN, SUPADMIN et CUSTOMER
                                .requestMatchers(
                                        HttpMethod.PATCH,
                                        "/api/v1/cards/update-closed/**"
                                ).hasAnyRole("ADMIN", "SUPADMIN", "CUSTOMER")

                                // Autres modifications des cartes : SUPADMIN uniquement
                                .requestMatchers(
                                        HttpMethod.PATCH,
                                        "/api/v1/cards/**"
                                ).hasRole("SUPADMIN")

                        // Modification des caisses
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/cash-boxes/**"
                        ).hasRole("SUPADMIN")

                        // Traitement des demandes de prêt
                        .requestMatchers(
                                "/api/v1/loan-requests/*/process"
                        ).hasRole("SUPADMIN")

                        // Historiques réservés au SUPADMIN
                        .requestMatchers(
                                HttpMethod.GET,
                                "/api/v1/cash-box/history",
                                "/api/v1/cash-box/*/history",
                                "/api/v1/cards/history",
                                "/api/v1/cards/*/history",
                                "/api/v1/deposits/history",
                                "/api/v1/deposits/*/history",
                                "/api/v1/loan-payments/history",
                                "/api/v1/loan-payments/*/history"
                        ).hasRole("SUPADMIN")

                        // =================================================
                        // 4. ROUTES ADMIN ET SUPADMIN
                        // =================================================

                        // Gestion des contacts
                        .requestMatchers(
                                "/api/v1/contacts",
                                "/api/v1/contacts/**"
                        ).hasAnyRole("ADMIN", "SUPADMIN")

                        // Modification des clients
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/customers/**"
                        ).hasAnyRole("ADMIN", "SUPADMIN")

                        // Mise à jour des conseils clients
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/customers/update-advise/**"
                        ).hasAnyRole("ADMIN", "SUPADMIN")

                        // Activation et désactivation des clients
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/customers/update-enabled/**"
                        ).hasAnyRole("ADMIN", "SUPADMIN")

                        // Modification des dépôts
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/deposits/**"
                        ).hasAnyRole("ADMIN", "SUPADMIN")

                        // Modification des remboursements et demandes de prêt
                        .requestMatchers(
                                HttpMethod.PUT,
                                "/api/v1/loan-payments/**",
                                "/api/v1/loan-requests"
                        ).hasAnyRole("ADMIN", "SUPADMIN")

                        // Modification des caisses
                        .requestMatchers(
                                HttpMethod.PATCH,
                                "/api/v1/cash-boxes/**"
                        ).hasAnyRole("ADMIN", "SUPADMIN")

                        // =================================================
                        // 5. ROUTES RÉSERVÉES AUX RÔLES AUTORISÉS
                        // =================================================

                        // Dépôts : ADMIN, SUPADMIN et CUSTOMER
                        .requestMatchers(
                                "/api/v1/deposits",
                                "/api/v1/deposits/**"
                        ).hasAnyRole("ADMIN", "SUPADMIN", "CUSTOMER")

                        // Utilisateurs
                        .requestMatchers(
                                "/api/v1/users/**"
                        ).hasAnyRole("ADMIN", "SUPADMIN", "CUSTOMER")

                        // =================================================
                        // 6. RESSOURCES ACCESSIBLES AUX UTILISATEURS CONNECTÉS
                        // =================================================

                        .requestMatchers(
                                "/api/v1/auth/me",
                                "/api/v1/regulations/**",
                                "/api/v1/cards/**",
                                "/api/v1/cash-box/**",
                                "/api/v1/messages/**",
                                "/api/v1/chats/**",
                                "/api/v1/agency-schedules/**",
                                "/api/v1/salary-payments/**",
                                "/api/v1/reports/**",
                                "/api/v1/contracts/**",
                                "/api/v1/unpaid-months/**",
                                "/api/v1/loan-requests/**",
                                "/api/v1/loan-payments/**"
                        ).authenticated()

                        // =================================================
                        // 7. RÈGLE PAR DÉFAUT
                        // =================================================

                        .anyRequest().authenticated()
                )

                // Filtre JWT avant l'authentification standard
                .addFilterBefore(
                        jwtAuthFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }

    // =========================================================
    // 8. CONFIGURATION CORS
    // =========================================================

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(List.of(
                "http://localhost:4200",
                "https://lisungi-x9vx.onrender.com"
        ));

        configuration.setAllowedMethods(List.of(
                "GET",
                "POST",
                "PUT",
                "DELETE",
                "PATCH",
                "OPTIONS"
        ));

        configuration.setAllowedHeaders(List.of("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    // =========================================================
    // 9. AUTHENTICATION MANAGER
    // =========================================================

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration config) throws Exception {

        return config.getAuthenticationManager();
    }

    // =========================================================
    // 10. PASSWORD ENCODER
    // =========================================================

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
