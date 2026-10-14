package com.megasupply.pos_backend.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Plain unit tests for JwtUtil. They start no Spring context and need no database.
 */
class JwtUtilTest {

    // A test-only Base64 secret that decodes to 37 bytes (the minimum is 32).
    private static final String TEST_SECRET = "dGVzdC1vbmx5LXNlY3JldC1rZXktMDEyMzQ1Njc4OUFCQ0RFRg==";

    private final JwtUtil jwtUtil = new JwtUtil(TEST_SECRET);

    private final UserDetails admin = User.withUsername("admin").password("x").roles("ADMIN").build();
    private final UserDetails cashier = User.withUsername("cashier").password("x").roles("CASHIER").build();

    @Test
    void accessTokenIsRecognisedAsAnAccessTokenOnly() {
        String token = jwtUtil.generateToken(admin);

        assertTrue(jwtUtil.isAccessToken(token));
        assertFalse(jwtUtil.isRefreshToken(token));
    }

    @Test
    void refreshTokenIsRecognisedAsARefreshTokenOnly() {
        String token = jwtUtil.generateRefreshToken(admin);

        assertTrue(jwtUtil.isRefreshToken(token));
        assertFalse(jwtUtil.isAccessToken(token));
    }

    @Test
    void tokenIsValidForItsOwnUser() {
        String token = jwtUtil.generateToken(admin);

        assertEquals("admin", jwtUtil.extractUsername(token));
        assertTrue(jwtUtil.validateToken(token, admin));
    }

    @Test
    void tokenIsNotValidForADifferentUser() {
        String token = jwtUtil.generateToken(admin);

        assertFalse(jwtUtil.validateToken(token, cashier));
    }

    @Test
    void secretShorterThan32BytesIsRejected() {
        // "c2hvcnQ=" is the Base64 text for the 5-byte word "short"
        assertThrows(IllegalStateException.class, () -> new JwtUtil("c2hvcnQ="));
    }

    @Test
    void secretThatIsNotBase64IsRejected() {
        assertThrows(IllegalStateException.class, () -> new JwtUtil("***not base64***"));
    }

    @Test
    void refreshTokensHaveUniqueIdsButAccessTokensHaveNone() {
        String refreshOne = jwtUtil.generateRefreshToken(admin);
        String refreshTwo = jwtUtil.generateRefreshToken(admin);

        assertNotNull(jwtUtil.extractTokenId(refreshOne));
        assertNotEquals(jwtUtil.extractTokenId(refreshOne), jwtUtil.extractTokenId(refreshTwo));
        assertNull(jwtUtil.extractTokenId(jwtUtil.generateToken(admin)));
    }
}
