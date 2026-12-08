package com.group.save.config;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(
            JwtUtils jwtUtils,
            UserDetailsService userDetailsService
    ) {
        this.jwtUtils = jwtUtils;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String path = request.getServletPath();

        // Routes publiques : ne pas tenter de lire le JWT.
        if (
                path.startsWith("/api/v1/auth/login") ||
                        path.startsWith("/api/v1/auth/register") ||
                        path.startsWith("/api/v1/auth/forgot-password") ||
                        path.startsWith("/api/v1/auth/reset-password") ||
                        path.startsWith("/api/v1/profiles") ||
                        path.startsWith("/api/v1/settings") ||
                        path.startsWith("/api/v1/customers/customer-login") ||
                        path.startsWith("/uploads/") ||
                        (
                                path.equals("/api/v1/contacts") &&
                                        "POST".equalsIgnoreCase(request.getMethod())
                        )
        ) {
            filterChain.doFilter(request, response);
            return;
        }

        String authHeader = request.getHeader("Authorization");

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authHeader.substring(7);

        try {
            String username = jwtUtils.extractUsername(token);

            if (
                    username != null &&
                            SecurityContextHolder.getContext().getAuthentication() == null
            ) {
                UserDetails userDetails =
                        userDetailsService.loadUserByUsername(username);

                if (jwtUtils.isTokenValid(token, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken =
                            new UsernamePasswordAuthenticationToken(
                                    userDetails,
                                    null,
                                    userDetails.getAuthorities()
                            );

                    authToken.setDetails(
                            new WebAuthenticationDetailsSource()
                                    .buildDetails(request)
                    );

                    SecurityContextHolder.getContext()
                            .setAuthentication(authToken);
                }
            }

        } catch (ExpiredJwtException e) {
            // Le token est expiré : ne pas authentifier la requête.
            SecurityContextHolder.clearContext();

        } catch (io.jsonwebtoken.JwtException | IllegalArgumentException e) {
            // Token invalide : ne pas authentifier la requête.
            SecurityContextHolder.clearContext();
        }

        // Spring Security décidera ensuite si l'accès est autorisé.
        filterChain.doFilter(request, response);
    }
}
