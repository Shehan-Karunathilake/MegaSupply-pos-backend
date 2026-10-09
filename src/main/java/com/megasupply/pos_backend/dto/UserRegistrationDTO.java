package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/**
 * Data Transfer Object for handling new user registration requests.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRegistrationDTO {
    @NotBlank(message = "Full name is required.")
    @Size(max = 100, message = "Full name must be 100 characters or fewer.")
    private String fullName;
    @NotBlank(message = "Username is required.")
    @Pattern(regexp = "^[A-Za-z0-9._-]{3,50}$", message = "Username must be 3 to 50 characters: letters, digits, dot, underscore or dash.")
    private String username;
    // BCrypt only uses the first 72 bytes of a password, so longer passwords are refused
    @NotBlank(message = "Password is required.")
    @Size(min = 8, max = 72, message = "Password must be 8 to 72 characters long.")
    private String password;
    @NotBlank(message = "Role is required.")
    private String role; // e.g., "ADMIN" or "CASHIER"
}