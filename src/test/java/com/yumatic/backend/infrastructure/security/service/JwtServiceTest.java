package com.yumatic.backend.infrastructure.security.service;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Base64;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtService")
class JwtServiceTest {

    private JwtService underTest;

    private final String secret = Base64.getEncoder().encodeToString(
            "my-very-secret-test-key-for-jwt-tokens-256-bits-long".getBytes());

    @BeforeEach
    void setUp() {
        underTest = new JwtService(secret);
    }

    @Test
    @DisplayName("Should generate token and extract subject")
    void shouldGenerateTokenAndExtractSubject() {
        // Arrange
        String userId = UUID.randomUUID().toString();

        // Act
        String token = underTest.generateToken(userId);
        String extractedSubject = underTest.extractSubject(token);

        // Assert
        assertThat(token).isNotNull();
        assertThat(extractedSubject).isEqualTo(userId);
    }

    @Test
    @DisplayName("Should validate token with correct user")
    void shouldValidateTokenCorrectly() {
        // Arrange
        String userId = UUID.randomUUID().toString();
        String token = underTest.generateToken(userId);

        // Act & Assert
        assertThat(underTest.validateToken(token, userId)).isTrue();
    }

    @Test
    @DisplayName("Should fail validation with wrong userId")
    void shouldFailValidationWithWrongUserId() {
        // Arrange
        String token = underTest.generateToken(UUID.randomUUID().toString());
        String differentUserId = UUID.randomUUID().toString();

        // Act & Assert
        assertThat(underTest.validateToken(token, differentUserId)).isFalse();
    }

    @Test
    @DisplayName("Should fail validation with expired token")
    void shouldFailValidationWithExpiredToken() {
        // Arrange
        Date issuedAt = new Date(System.currentTimeMillis() - TimeUnit.HOURS.toMillis(2)); // 2h ago.
        Date expiredAt = new Date(System.currentTimeMillis() - TimeUnit.HOURS.toMillis(1)); // 1h ago.

        String userId = UUID.randomUUID().toString();

        String expiredToken = Jwts.builder()
                .subject(userId)
                .issuedAt(issuedAt)
                .expiration(expiredAt)
                .signWith(Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret)))
                .compact();

        // Act & Assert
        assertThat(underTest.validateToken(expiredToken, userId)).isFalse();
    }

}
