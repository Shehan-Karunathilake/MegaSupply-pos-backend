package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.AuthRequestDTO;
import com.megasupply.pos_backend.dto.AuthResponseDTO;
import com.megasupply.pos_backend.dto.RefreshTokenRequestDTO;
import com.megasupply.pos_backend.dto.UserRegistrationDTO;
import com.megasupply.pos_backend.entity.User;
import com.megasupply.pos_backend.entity.enums.Role;
import com.megasupply.pos_backend.repo.UserRepo;
import com.megasupply.pos_backend.security.CustomUserDetailsService;
import com.megasupply.pos_backend.security.JwtUtil;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import com.megasupply.pos_backend.security.LoginAttemptService;
import com.megasupply.pos_backend.exception.BadRequestException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import com.megasupply.pos_backend.security.TokenRevocationService;

/**
 * REST Controller handling user authentication, registration, and secure token management.
 * Implements a dual-token architecture (Access & Refresh Tokens) and securely dispatches
 * Role-Based Access Control (RBAC) data to the client frontend.
 * * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Slf4j
@RestController
@RequestMapping("api/v1/auth")
@CrossOrigin
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;
    private final LoginAttemptService loginAttemptService;
    private final TokenRevocationService tokenRevocationService;

    /**
     * Constructor injection for required security, utility, and repository components.
     */
    public AuthController(AuthenticationManager authenticationManager, CustomUserDetailsService userDetailsService, JwtUtil jwtUtil, UserRepo userRepo, PasswordEncoder passwordEncoder, LoginAttemptService loginAttemptService, TokenRevocationService tokenRevocationService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
        this.loginAttemptService = loginAttemptService;
        this.tokenRevocationService = tokenRevocationService;
    }

    /**
     * Registers a new employee/user in the system with a securely hashed password.
     *
     * @param registrationDTO Data Transfer Object containing the new user's details in plain text.
     * @return ResponseEntity with a StandardResponse indicating successful registration.
     */
    @PostMapping("/register")
    public ResponseEntity<StandardResponse> register(@Valid @RequestBody UserRegistrationDTO registrationDTO) {

        // 1. Verify username availability to prevent database constraint violations
        if (userRepo.findByUsername(registrationDTO.getUsername()).isPresent()) {
            return new ResponseEntity<>(
                    new StandardResponse(400, "Bad Request", "Username already exists!"),
                    HttpStatus.BAD_REQUEST
            );
        }

        // 2. Initialize a new User entity and map the incoming payload
        User newUser = new User();
        newUser.setFullName(registrationDTO.getFullName());
        newUser.setUsername(registrationDTO.getUsername());

        // Safely parse the string role to the Role Enum (e.g., "admin" -> Role.ADMIN)
        try {
            newUser.setRole(Role.valueOf(registrationDTO.getRole().trim().toUpperCase()));
        } catch (IllegalArgumentException e) {
            throw new BadRequestException("Role must be ADMIN or CASHIER.");
        }
        newUser.setActive(true);

        // 3. Cryptographically hash the plain text password BEFORE persisting to the database
        String hashedPassword = passwordEncoder.encode(registrationDTO.getPassword());
        newUser.setPassword(hashedPassword);

        // 4. Persist the secured user record
        userRepo.save(newUser);

        return new ResponseEntity<>(
                new StandardResponse(201, "Created", "User registered successfully!"),
                HttpStatus.CREATED
        );
    }

    /**
     * Authenticates user credentials, generates secure JWTs, and dispatches the user's role
     * to enable dynamic UI rendering on the frontend client.
     *
     * @param authRequest Payload containing the login username and password.
     * @return ResponseEntity containing the AuthResponseDTO with tokens and the assigned Role.
     */
    @PostMapping("/login")
    public ResponseEntity<StandardResponse> login(@RequestBody AuthRequestDTO authRequest, HttpServletRequest httpRequest) {
        // 0. 💡 Brute-force protection: refuse the attempt while this username + computer is locked out
        String attemptKey = loginAttemptService.keyFor(authRequest.getUsername(), httpRequest.getRemoteAddr());
        if (loginAttemptService.isBlocked(attemptKey)) {
            log.warn("Login refused (locked out) for user '{}' from {}", safe(authRequest.getUsername()), httpRequest.getRemoteAddr());
            return new ResponseEntity<>(
                    new StandardResponse(429, "Too Many Requests", "Too many failed login attempts. Please try again in 15 minutes."),
                    HttpStatus.TOO_MANY_REQUESTS
            );
        }

        try {
            // 1. Authenticate the user credentials via Spring Security's AuthenticationManager
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );
        } catch (Exception e) {
            loginAttemptService.recordFailure(attemptKey); // count the wrong password
            log.warn("Login failed for user '{}' from {}", safe(authRequest.getUsername()), httpRequest.getRemoteAddr());
            return new ResponseEntity<>(
                    new StandardResponse(401, "Unauthorized", "Invalid username or password!"),
                    HttpStatus.UNAUTHORIZED
            );
        }

        // Correct password: forget earlier failed attempts
        loginAttemptService.recordSuccess(attemptKey);
        log.info("Login successful for user '{}' from {}", safe(authRequest.getUsername()), httpRequest.getRemoteAddr());

        // 2. Load the authenticated user's details required for JWT payload generation
        final UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());

        // 3. 💡 NEW: Fetch the actual User entity from the database to extract their specific Role (ADMIN/CASHIER)
        User user = userRepo.findByUsername(authRequest.getUsername())
                .orElseThrow(() -> new RuntimeException("Authenticated user data could not be retrieved."));

        // 4. Generate both the short-lived Access Token and long-lived Refresh Token
        final String accessToken = jwtUtil.generateToken(userDetails);
        final String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        // 5. 💡 UPDATED: Package both tokens AND the user role into the response DTO for the frontend
        AuthResponseDTO authResponse = new AuthResponseDTO(
                userDetails.getUsername(),
                user.getRole().name(), // Extracts "ADMIN" or "CASHIER"
                accessToken,
                refreshToken
        );

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", authResponse),
                HttpStatus.OK
        );
    }

    /**
     * Issues a new Access Token using a valid Refresh Token without requiring manual user login.
     * Also securely re-transmits the user's role to maintain frontend UI state.
     *
     * @param requestDTO Payload containing the active Refresh Token.
     * @return ResponseEntity containing the new Access Token, existing Refresh Token, and Role.
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<StandardResponse> refreshToken(@RequestBody RefreshTokenRequestDTO requestDTO) {
        String requestRefreshToken = requestDTO.getRefreshToken();

        try {
            // Extract the username (subject) from the provided Refresh Token
            String username = jwtUtil.extractUsername(requestRefreshToken);

            if (username != null && jwtUtil.isRefreshToken(requestRefreshToken)) {
                // 💡 A refresh token without an id (issued before logout support) or one that was cancelled
                // at logout is refused. The user simply has to log in again.
                String tokenId = jwtUtil.extractTokenId(requestRefreshToken);
                if (tokenId == null || tokenRevocationService.isRevoked(tokenId)) {
                    return new ResponseEntity<>(
                            new StandardResponse(401, "Unauthorized", "Invalid or Expired Refresh Token! Please login again."),
                            HttpStatus.UNAUTHORIZED
                    );
                }

                // Load user details from the database
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // Validate the token's cryptographic signature and expiration timeline
                // 💡 A deactivated account can no longer refresh its session
                if (userDetails.isEnabled() && jwtUtil.validateToken(requestRefreshToken, userDetails)) {

                    // Generate a brand new short-lived Access Token
                    String newAccessToken = jwtUtil.generateToken(userDetails);

                    // 💡 NEW: Re-fetch the user to ensure the frontend role state is maintained upon refresh
                    User user = userRepo.findByUsername(username)
                            .orElseThrow(() -> new RuntimeException("User not found during token refresh."));

                    // 💡 UPDATED: Return the new Access Token along with the resolved Role
                    AuthResponseDTO authResponse = new AuthResponseDTO(
                            username,
                            user.getRole().name(),
                            newAccessToken,
                            requestRefreshToken
                    );

                    return new ResponseEntity<>(
                            new StandardResponse(200, "Token Refreshed Successfully", authResponse),
                            HttpStatus.OK
                    );
                }
            }
        } catch (Exception e) {
            // Gracefully handle cases where the token is malformed, tampered with, or expired
            return new ResponseEntity<>(
                    new StandardResponse(401, "Unauthorized", "Invalid or Expired Refresh Token! Please login again."),
                    HttpStatus.UNAUTHORIZED
            );
        }

        // Fallback response for any other unexpected authentication failures
        return new ResponseEntity<>(
                new StandardResponse(401, "Unauthorized", "Authentication Failed!"),
                HttpStatus.UNAUTHORIZED
        );
    }

    /**
     * Makes a user-typed value safe to write into the log file: removes line breaks (so nobody can fake
     * extra log lines) and cuts very long text.
     */
    private static String safe(String value) {
        if (value == null) return "";
        String cleaned = value.replaceAll("[\\r\\n\\t]", "_");
        return cleaned.length() > 50 ? cleaned.substring(0, 50) : cleaned;
    }

    /**
     * Logs the user out on the SERVER: the refresh token is added to the revoked list, so it can never
     * be used to get a new access token again.
     * Mapped to POST /api/v1/auth/logout. It is public because the access token may already have expired;
     * only someone who holds the refresh token can cancel it.
     * (The short-lived access token still works until it expires, at most 15 minutes.)
     */
    @PostMapping("/logout")
    public ResponseEntity<StandardResponse> logout(@RequestBody RefreshTokenRequestDTO requestDTO) {
        String refreshToken = requestDTO.getRefreshToken();

        try {
            if (refreshToken != null && jwtUtil.isRefreshToken(refreshToken)) {
                tokenRevocationService.revoke(
                        jwtUtil.extractTokenId(refreshToken),
                        jwtUtil.extractExpiration(refreshToken)
                );
                log.info("User '{}' logged out", safe(jwtUtil.extractUsername(refreshToken)));
            }
        } catch (Exception e) {
            // A token that is already expired or invalid cannot be used anyway, so there is nothing to cancel
        }

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", "Logged out successfully."),
                HttpStatus.OK
        );
    }
}
