package com.megasupply.pos_backend.controller;

import com.megasupply.pos_backend.dto.AuthRequestDTO;
import com.megasupply.pos_backend.dto.AuthResponseDTO;
import com.megasupply.pos_backend.security.CustomUserDetailsService;
import com.megasupply.pos_backend.security.JwtUtil;
import com.megasupply.pos_backend.util.StandardResponse;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

/**
 * Controller handling user authentication requests such as login.
 */
@RestController
@RequestMapping("api/v1/auth")
@CrossOrigin
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final CustomUserDetailsService userDetailsService;
    private final JwtUtil jwtUtil;

    // Constructor injection for security components
    public AuthController(AuthenticationManager authenticationManager, CustomUserDetailsService userDetailsService, JwtUtil jwtUtil) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        this.jwtUtil = jwtUtil;
    }

    /**
     * Authenticates user credentials and returns a valid JWT token.
     *
     * @param authRequest Data Transfer Object containing username and password.
     * @return ResponseEntity containing a StandardResponse with the AuthResponseDTO payload.
     */
    @PostMapping("/login")
    public ResponseEntity<StandardResponse> login(@RequestBody AuthRequestDTO authRequest) {
        try {
            // 1. Authenticate the user using Spring Security's AuthenticationManager
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(authRequest.getUsername(), authRequest.getPassword())
            );
        } catch (Exception e) {
            // Throw exception if authentication fails
            return new ResponseEntity<>(
                    new StandardResponse(401, "Unauthorized", "Invalid username or password!"),
                    HttpStatus.UNAUTHORIZED
            );
        }

        // 2. If authentication is successful, load user details
        final UserDetails userDetails = userDetailsService.loadUserByUsername(authRequest.getUsername());

        // 3. Generate a new JWT token for the authenticated user
        final String jwtToken = jwtUtil.generateToken(userDetails);

        // 4. Wrap the token in the response DTO and return
        AuthResponseDTO authResponse = new AuthResponseDTO(userDetails.getUsername(), jwtToken);

        return new ResponseEntity<>(
                new StandardResponse(200, "Success", authResponse),
                HttpStatus.OK
        );
    }
}