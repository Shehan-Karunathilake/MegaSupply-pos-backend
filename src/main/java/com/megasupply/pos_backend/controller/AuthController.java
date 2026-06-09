package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.AuthRequestDTO;
import com.megasupply.pos_backend.dto.AuthResponseDTO;
import com.megasupply.pos_backend.dto.UserRegistrationDTO;
import com.megasupply.pos_backend.entity.User;
import com.megasupply.pos_backend.entity.enums.Role; // 💡 Added the Role Enum import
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
 * Controller handling user authentication and registration.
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

        // 💡 THE FIX: Convert the incoming String role into the required Enum type
        // .toUpperCase() is added to safely handle inputs like "admin" or "Admin" from Postman
        newUser.setRole(Role.valueOf(registrationDTO.getRole().toUpperCase()));

        newUser.setActive(true);

        // 3. ✨ THE MAGIC: Hash the plain text password BEFORE saving it to the database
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
     * Authenticates user credentials and returns a valid JWT token.
     */
    @PostMapping("/login")
    public ResponseEntity<StandardResponse> login(@RequestBody AuthRequestDTO authRequest) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );
        } catch (Exception e) {
            return new ResponseEntity<>(
                    new StandardResponse(401, "Unauthorized", "Invalid username or password!"),
                    HttpStatus.UNAUTHORIZED
            );
        }

        final UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());
        final String jwtToken = jwtUtil.generateToken(userDetails);
        AuthResponseDTO authResponse = new AuthResponseDTO(userDetails.getUsername(), jwtToken);

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", authResponse),
                HttpStatus.OK
        );
    }
}