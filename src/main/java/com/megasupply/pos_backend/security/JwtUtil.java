package com.megasupply.pos_backend.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Utility class responsible for generating, extracting, and validating JSON Web Tokens (JWT).
 * This class now supports dual-token architecture: short-lived Access Tokens and long-lived Refresh Tokens.
 * * @author K.A.S.S. Karunathillake (Reg: 123598878)
 */
@Component
public class JwtUtil {

    // A securely generated 256-bit base64-encoded secret key for signing the JWT.
    // In a production environment, this should be stored securely in application.properties or environment variables.
    public static final String SECRET = "5367566B59703373367639792F423F4528482B4D6251655468576D5A71347437";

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
        byte[] keyBytes = Decoders.BASE64.decode(SECRET);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}