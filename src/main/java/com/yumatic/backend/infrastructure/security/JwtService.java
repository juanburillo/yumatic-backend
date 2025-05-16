package com.yumatic.backend.infrastructure.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;

/**
 * Service class responsible for handling JWT token generation and validation.
 */
@Service
public class JwtService {

    private final SecretKey key;

    /**
     * Constructs a JwtService using the provided Base64-encoded secret key.
     *
     * @param secret the Base64-encoded secret key used to sign and verify JWT tokens.
     */
    public JwtService(@Value("${jwt.secret}") String secret) {
        byte[] keyBytes = Decoders.BASE64.decode(secret);
        this.key = Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generates a signed JWT token containing the specified email as the subject.
     *
     * @param email the user email to include in the token's subject.
     * @return a signed and compact JWT token string.
     */
    private String generateToken(String email) {
        Map<String, Object> claims = new HashMap<>();

        return Jwts.builder()
                .claims()
                .add(claims)
                .subject(email)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + TimeUnit.HOURS.toMillis(24))) // 24 hours.
                .and()
                .signWith(key)
                .compact();
    }

    /**
     * Extracts the email (subject) from a token.
     *
     * @param token the JWT token.
     * @return the email (subject) embedded in the token.
     */
    private String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /**
     * Validates a token by checking that the subject matches the provided user details
     * and that the token is not expired.
     *
     * @param token the JWT token.
     * @param userDetails the expected user details.
     * @return true if the token is valid, false otherwise.
     */
    private boolean validateToken(String token, UserDetails userDetails) {
        String email = extractEmail(token);
        // Remember email is used as a username.
        return (email.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    /**
     * Extracts a specific claim from a JWT token using a provided resolver function,
     *
     * @param token the JWT token.
     * @param claimResolver a function to extract a claim from the token's claims.
     * @return the extracted claim.
     * @param <T> the type of the claim.
     */
    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    /**
     * Parses and retrieves all claims from a signed JWT token.
     *
     * @param token the JWT token.
     * @return the decoded claims.
     */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * Extracts the expiration date from a JWT token.
     *
     * @param token the JWT token.
     * @return the expiration date.
     *
     */
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    /**
     * Checks whether a JWT token has expired.
     *
     * @param token the JWT token.
     * @return true if the token has expired, false otherwise.
     */
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

}
