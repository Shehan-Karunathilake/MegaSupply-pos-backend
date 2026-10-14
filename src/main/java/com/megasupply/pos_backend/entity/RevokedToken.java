package com.megasupply.pos_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * A refresh token that was cancelled at logout. A revoked token is refused even though its
 * signature and expiry date are still valid. Rows are deleted automatically once the token
 * would have expired anyway.
 */
@Entity
@Table(name = "revoked_tokens")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RevokedToken {

    /** The token's unique id (the "jti" claim inside the JWT). */
    @Id
    @Column(name = "token_id", length = 64, nullable = false, updatable = false)
    private String tokenId;

    /** When the token expires on its own (milliseconds since 1970). After that the row is useless. */
    @Column(name = "expires_at_millis", nullable = false)
    private long expiresAtMillis;
}
