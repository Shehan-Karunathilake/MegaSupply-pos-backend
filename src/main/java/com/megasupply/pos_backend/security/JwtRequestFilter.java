package com.megasupply.pos_backend.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import java.io.IOException;

/**
 * Custom security filter that intercepts every incoming HTTP request.
 * It checks for the presence of a valid JWT in the Authorization header.
 */
@Component
public class JwtRequestFilter extends OncePerRequestFilter {

    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    // Constructor injection for required security utilities
    public JwtRequestFilter(CustomUserDetailsService userDetailsService, JwtUtil jwtUtil) {
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Core filtering logic executed once per incoming request.
     *
     * @param request     The incoming HTTP request.
     * @param response    The HTTP response.
     * @param filterChain The chain of subsequent filters.
     * @throws ServletException If a servlet-specific error occurs.
     * @throws IOException      If an I/O error occurs during processing.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        // 1. Extract the Authorization header from the incoming request
        final String authorizationHeader = request.getHeader("Authorization");

        String username = null;
        String jwt = null;

        // 2. Validate if the header exists and starts with the standard "Bearer " prefix
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            jwt = authorizationHeader.substring(7); // Remove "Bearer " to isolate the token
            try {
                username = jwtUtil.extractUsername(jwt);
            } catch (Exception e) {
                logger.warn("JWT Token parsing failed or expired.");
            }
        }

        // Only ACCESS tokens may authenticate API calls (a refresh token must never work here)
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null
                && jwtUtil.isAccessToken(jwt)) {

            // Load the user data from the database (the account may have been deleted since the token was issued)
            UserDetails userDetails = null;
            try {
                userDetails = this.userDetailsService.loadUserByUsername(username);
            } catch (UsernameNotFoundException e) {
                logger.warn("JWT belongs to a user that no longer exists: " + username);
            }

            // 4. Validate the token signature and expiration, and make sure the account is still active
            if (userDetails != null && userDetails.isEnabled() && jwtUtil.validateToken(jwt, userDetails)) {

                // Create an authentication token using the verified user details
                UsernamePasswordAuthenticationToken authenticationToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());

                // Attach request details (e.g., IP address, session ID) to the authentication token
                authenticationToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // Finalize the authentication by setting it in the global SecurityContext
                SecurityContextHolder.getContext().setAuthentication(authenticationToken);
            }
        }

        // 5. Proceed to the next filter in the chain (or directly to the controller if no other filters exist)
        filterChain.doFilter(request, response);
    }
}