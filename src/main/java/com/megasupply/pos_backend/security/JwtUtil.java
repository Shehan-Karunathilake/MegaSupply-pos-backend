package com.megasupply.pos_backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;
import org.springframework.beans.factory.annotation.Value;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;
import java.util.UUID;

/**
 * Utility class responsible for generating, extracting, and validating JSON Web Tokens (JWT).
 * This class now supports dual-token architecture: short-lived Access Tokens and long-lived Refresh Tokens.
 * * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Component
public class JwtUtil {

    // Claim that marks what a token may be used for. This stops a long-lived REFRESH token
    // from being accepted as an ACCESS token (and vice versa).
    private static final String TOKEN_TYPE_CLAIM = "type";
    private static final String TYPE_ACCESS = "access";
    private static final String TYPE_REFRESH = "refresh";

    // The signing key is built once at startup from the app.jwt.secret property (JWT_SECRET env variable).
    private final Key signKey;

    /**
     * Reads the Base64 secret from configuration and fails fast if it is missing or too short,
     * so the application never starts with a weak signing key.
     */
    public JwtUtil(@Value("${app.jwt.secret}") String secret) {
        byte[] keyBytes;
        try {
            keyBytes = Decoders.BASE64.decode(secret);
        } catch (RuntimeException e) {
            throw new IllegalStateException("JWT_SECRET must be a valid Base64 string.", e);
        }
        if (keyBytes.length < 32) {
            throw new IllegalStateException("JWT_SECRET must decode to at least 32 bytes (256 bits).");
        }
        this.signKey = Keys.hmacShaKeyFor(keyBytes);
    }

    /** @return true only if the token was issued as a short-lived ACCESS token. */
    public boolean isAccessToken(String token) {
        return TYPE_ACCESS.equals(extractClaim(token, claims -> claims.get(TOKEN_TYPE_CLAIM, String.class)));
    }

    /** @return true only if the token was issued as a long-lived REFRESH token. */
    public boolean isRefreshToken(String token) {
        return TYPE_REFRESH.equals(extractClaim(token, claims -> claims.get(TOKEN_TYPE_CLAIM, String.class)));
    }

    /**
     * @return the unique id (jti) of a token, or null when it has none
     *         (access tokens, and refresh tokens issued before logout support existed).
     */
    public String extractTokenId(String token) {
        return extractClaim(token, Claims::getId);
    }

    /**
     * Extracts the username (subject) from the provided token.
     *
     * @param token The JWT string.
     * @return The extracted username.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Extracts the expiration date from the provided token.
     *
     * @param token The JWT string.
     * @return The expiration date.
     */
    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Generic method to extract a specific claim from the token.
     *
     * @param token          The JWT string.
     * @param claimsResolver Function to resolve the desired claim.
     * @param <T>            The type of the claim.
     * @return The extracted claim value.
     */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /**
     * Parses the JWT and retrieves all contained claims.
     *
     * @param token The JWT string.
     * @return Claims object containing all token data.
     */
    private Claims extractAllClaims(String token) {
        return Jwts
                .parserBuilder()
                .setSigningKey(getSignKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    /**
     * Checks if the provided token has expired.
     *
     * @param token The JWT string.
     * @return True if expired, false otherwise.
     */
    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    /**
     * Validates the token against the authenticated user details.
     *
     * @param token       The JWT string.
     * @param userDetails The authenticated user's details.
     * @return True if the token is valid for the given user, false otherwise.
     */
    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    /**
     * Generates a short-lived Access Token for the specified user details.
     * This token is used for daily API authentication.
     *
     * @param userDetails The authenticated user's details.
     * @return A signed JWT string valid for 15 minutes.
     */
    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(TOKEN_TYPE_CLAIM, TYPE_ACCESS);   // new line
        // 1000ms * 60s * 15m = 15 Minutes validity
        return createToken(claims, userDetails.getUsername(), 1000 * 60 * 15);
    }

    /**
     * Generates a long-lived Refresh Token for the specified user details.
     * This token is strictly used to request new Access Tokens when they expire.
     *
     * @param userDetails The authenticated user's details.
     * @return A signed JWT string valid for 7 days.
     */
    public String generateRefreshToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put(TOKEN_TYPE_CLAIM, TYPE_REFRESH);   // new line
        claims.put("jti", UUID.randomUUID().toString()); // unique id, so this one token can be revoked at logout
        // 1000ms * 60s * 60m * 24h * 7d = 7 Days validity
        // Note: 'L' is appended to 1000 to cast the multiplication to a long, preventing integer overflow.
        return createToken(claims, userDetails.getUsername(), 1000L * 60 * 60 * 24 * 7);
    }

    /**
     * Constructs the JWT with specified claims, subject, issue date, dynamic expiration, and signing algorithm.
     *
     * @param claims         Additional claims to include in the token payload.
     * @param userName       The subject (username) of the token.
     * @param expirationTime The validity duration in milliseconds.
     * @return The fully constructed and signed JWT string.
     */
    private String createToken(Map<String, Object> claims, String userName, long expirationTime) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(userName)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + expirationTime)) // Dynamic expiration injected here
                .signWith(getSignKey(), SignatureAlgorithm.HS256)
                .compact();
    }

    /**
     * Decodes the secret string and converts it into a cryptographic Key object.
     *
     * @return The HMAC-SHA cryptographic key.
     */
    private Key getSignKey() {
        return signKey;
    }
}