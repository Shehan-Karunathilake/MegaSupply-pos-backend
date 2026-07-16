package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) for Authentication Responses.
 *
 * This class acts as the payload sent back to the frontend client (e.g., Angular)
 * after a successful user login. It securely packages the user's identity, their
 * authorization role, and the cryptographic tokens required to maintain a secure session.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Data // Lombok: Automatically generates Getters, Setters, toString, equals, and hashCode methods at compile time
@NoArgsConstructor // Lombok: Generates an empty default constructor, which is required by JSON parsers like Jackson
@AllArgsConstructor // Lombok: Generates a constructor that accepts values for all fields
public class AuthResponseDTO {

    /**
     * The unique identifier (username) of the successfully authenticated user.
     */
    private String username;

    /**
     * The system role assigned to the user (e.g., "ADMIN", "CASHIER").
     * Used by the frontend client to implement Role-Based Access Control (RBAC) and dynamically render the UI.
     */
    private String role;

    /**
     * The short-lived JSON Web Token (JWT) used for immediate API authorization.
     * This acts as a temporary VIP pass for backend requests and typically expires quickly (e.g., 15 minutes) for maximum security.
     */
    private String accessToken;

    /**
     * The long-lived refresh token.
     * Acts as a master key stored securely on the client side (e.g., valid for 7 days).
     * It is used to silently request a fresh access token when the current one expires,
     * ensuring a seamless user experience without requiring repeated logins.
     */
    private String refreshToken;
}