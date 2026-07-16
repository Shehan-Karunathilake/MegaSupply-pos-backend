package com.megasupply.pos_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Data Transfer Object (DTO) for handling Refresh Token requests.
 *
 * This class acts as the payload receiver when the frontend client (e.g., Angular)
 * requests a new short-lived Access Token after the original one has expired.
 * It securely carries the long-lived refresh token back to the server for validation.
 *
 * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Data // Lombok: Automatically generates Getters, Setters, toString, equals, and hashCode methods at compile time
@NoArgsConstructor // Lombok: Generates an empty default constructor, which is required by JSON deserializers like Jackson
@AllArgsConstructor // Lombok: Generates a constructor that accepts values for all declared fields
public class RefreshTokenRequestDTO {

    /**
     * The secure, long-lived refresh token string provided by the client.
     * The backend Authentication Controller will verify this exact token against the
     * database records before issuing a fresh Access Token.
     */
    private String refreshToken;
}