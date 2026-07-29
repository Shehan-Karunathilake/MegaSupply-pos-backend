package com.megasupply.pos_backend.config;

import org.springframework.data.domain.AuditorAware;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Implementation of Spring Data's AuditorAware interface.
 * Extracts the currently authenticated user's details from the JWT Security Context.
 * This ensures that every historical database change logs the exact user responsible.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Component("auditorAware")
public class AuditorAwareImpl implements AuditorAware<String> {

    @Override
    public Optional<String> getCurrentAuditor() {
        // Retrieve the current authentication token from the security context
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        // If no user is logged in (e.g., during system startup or automated background jobs)
        if (authentication == null || !authentication.isAuthenticated() || authentication.getPrincipal().equals("anonymousUser")) {
            return Optional.of("SYSTEM"); // Default fallback for automated operations
        }

        // Return the username (extracted from the JWT token) of the logged-in cashier/admin
        return Optional.of(authentication.getName());
    }
}