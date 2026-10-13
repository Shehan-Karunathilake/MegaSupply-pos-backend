package com.megasupply.pos_backend.util;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

/**
 * Small helper for asking "who is making this request?" from anywhere in the application.
 */
public final class SecurityUtils {

    private SecurityUtils() {
        // Utility class: not meant to be instantiated
    }

    /**
     * @return true only when the current request is authenticated and the user has the ADMIN role.
     */
    public static boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null
                && authentication.getAuthorities().stream()
                .anyMatch(authority -> "ROLE_ADMIN".equals(authority.getAuthority()));
    }


    /**
     * @return the username of the logged-in user, or "anonymous" when nobody is logged in.
     *         Used to record WHO did something in the log file.
     */
    public static String currentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return (authentication != null && authentication.isAuthenticated()) ? authentication.getName() : "anonymous";
    }
}
