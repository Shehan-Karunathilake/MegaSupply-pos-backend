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

/**
 * Controller handling user authentication, registration, and secure token management.
 * Implements a dual-token architecture (Access & Refresh Tokens) for enhanced security.
 * * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@RestController
@RequestMapping("api/v1/auth")
@CrossOrigin
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;
    private final UserRepo userRepo;
    private final PasswordEncoder passwordEncoder;

    // Constructor injection for all required security and database components
    public AuthController(AuthenticationManager authenticationManager, CustomUserDetailsService userDetailsService, JwtUtil jwtUtil, UserRepo userRepo, PasswordEncoder passwordEncoder) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
        this.userRepo = userRepo;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registers a new user in the system with a securely hashed password.
     *
     * @param registrationDTO DTO containing the new user's details in plain text.
     * @return StandardResponse indicating successful registration.
     */
    @PostMapping("/register")
    public ResponseEntity<StandardResponse> register(@RequestBody UserRegistrationDTO registrationDTO) {

        // 1. Check if the username already exists to prevent duplicates
        if (userRepo.findByUsername(registrationDTO.getUsername()).isPresent()) {
            return new ResponseEntity<>(
                    new StandardResponse(400, "Bad Request", "Username already exists!"),
                    HttpStatus.BAD_REQUEST
            );
        }

        // 2. Create a new User entity and map the incoming details
        User newUser = new User();
        newUser.setFullName(registrationDTO.getFullName());
        newUser.setUsername(registrationDTO.getUsername());

        // Safely convert the string role to the Role Enum (e.g., "admin" -> Role.ADMIN)
        newUser.setRole(Role.valueOf(registrationDTO.getRole().toUpperCase()));
        newUser.setActive(true);

        // 3. Hash the plain text password BEFORE saving it to the database
        String hashedPassword = passwordEncoder.encode(registrationDTO.getPassword());
        newUser.setPassword(hashedPassword);

        // 4. Save the secured user record to the database
        userRepo.save(newUser);

        return new ResponseEntity<>(
                new StandardResponse(201, "Created", "User registered successfully!"),
                HttpStatus.CREATED
        );
    }

    /**
     * Authenticates user credentials and returns both Access and Refresh tokens.
     *
     * @param authRequest DTO containing username and password.
     * @return StandardResponse containing the AuthResponseDTO with both tokens.
     */
    @PostMapping("/login")
    public ResponseEntity<StandardResponse> login(@RequestBody AuthRequestDTO authRequest) {
        try {
            // Authenticate the user via Spring Security
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );
        } catch (Exception e) {
            return new ResponseEntity<>(
                    new StandardResponse(401, "Unauthorized", "Invalid username or password!"),
                    HttpStatus.UNAUTHORIZED
            );
        }

        // Load the authenticated user's details
        final UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());

        // Generate both short-lived Access Token and long-lived Refresh Token
        final String accessToken = jwtUtil.generateToken(userDetails);
        final String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        // Package both tokens into the response DTO
        AuthResponseDTO authResponse = new AuthResponseDTO(userDetails.getUsername(), accessToken, refreshToken);

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", authResponse),
                HttpStatus.OK
        );
    }

    /**
     * Issues a new Access Token using a valid Refresh Token without requiring user credentials.
     *
     * @param requestDTO DTO containing the valid Refresh Token.
     * @return StandardResponse containing the new Access Token and the existing Refresh Token.
     */
    @PostMapping("/refresh-token")
    public ResponseEntity<StandardResponse> refreshToken(@RequestBody RefreshTokenRequestDTO requestDTO) {
        String requestRefreshToken = requestDTO.getRefreshToken();

        try {
            // Extract the username from the provided Refresh Token
            String username = jwtUtil.extractUsername(requestRefreshToken);

            if (username != null) {
                // Load user details from the database
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // Validate the token (checks signature and expiration date)
                if (jwtUtil.validateToken(requestRefreshToken, userDetails)) {

                    // Generate a brand new short-lived Access Token
                    String newAccessToken = jwtUtil.generateToken(userDetails);

                    // Return the new Access Token while keeping the same Refresh Token
                    AuthResponseDTO authResponse = new AuthResponseDTO(username, newAccessToken, requestRefreshToken);
                    return new ResponseEntity<>(
                            new StandardResponse(200, "Token Refreshed Successfully", authResponse),
                            HttpStatus.OK
                    );
                }
            }
        } catch (Exception e) {
            // Handle cases where the token is malformed, tampered with, or expired
            return new ResponseEntity<>(
                    new StandardResponse(403, "Forbidden", "Invalid or Expired Refresh Token! Please login again."),
                    HttpStatus.FORBIDDEN
            );
        }

        // Fallback for any other authentication failures during refresh
        return new ResponseEntity<>(
                new StandardResponse(403, "Forbidden", "Authentication Failed!"),
                HttpStatus.FORBIDDEN
        );
    }
}