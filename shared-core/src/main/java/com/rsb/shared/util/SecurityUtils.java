package com.rsb.shared.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Optional;



/*
    We created this same SecurityUtils in driver and location service
    For Ride and other upcoming services, we will use this SecurityUtils from shared-core (it is good practice for clean architecture)
*/
public final class SecurityUtils {

    private SecurityUtils() {}

    /**
     * Get current Authentication
     */
    public static Optional<Authentication> getAuthentication() {
        return Optional.ofNullable(
                SecurityContextHolder.getContext().getAuthentication()
        );
    }

    /**
     * Extract JWT token
     */
    public static Optional<Jwt> getJwt() {
        return getAuthentication()
                .filter(auth -> auth.getPrincipal() instanceof Jwt)
                .map(auth -> (Jwt) auth.getPrincipal());
    }

    /**
     * Get logged-in user email
     */
    public static String getCurrentUserEmail() {
        return getJwt()
                .map(jwt -> jwt.getClaimAsString("email"))
                .orElseThrow(() ->
                        new IllegalStateException("User email not found in JWT"));
    }

    /**
     * Get Keycloak userId (sub)
     */
    public static String getUserId() {
        return getJwt()
                .map(jwt -> jwt.getSubject())
                .orElseThrow(() ->
                        new IllegalStateException("User id not found in JWT"));
    }

    /**
     * Get raw Bearer token (for service-to-service calls)
     */
    public static String getBearerToken() {
        return getJwt()
                .map(jwt -> "Bearer " + jwt.getTokenValue())
                .orElseThrow(() ->
                        new IllegalStateException("JWT token not found"));
    }
}