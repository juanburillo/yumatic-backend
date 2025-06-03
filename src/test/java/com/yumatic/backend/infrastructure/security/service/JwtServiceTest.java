package com.yumatic.backend.infrastructure.security.service;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Base64;
import java.util.Date;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtService")
public class JwtServiceTest {

    private JwtService underTest;

    private final String secret = Base64.getEncoder().encodeToString(
            "my-very-secret-test-key-for-jwt-tokens-256-bits-long".getBytes());

    @BeforeEach
    void setUp() {
        underTest = new JwtService(secret);
    }

    @Test
    @DisplayName("Should generate token and extract email")
    void shouldGenerateTokenAndExtractEmail() {
        // Arrange
        String email = "test@example.com";

        // Act
        String token = underTest.generateToken(email);
        String extractedEmail = underTest.extractEmail(token);

        // Assert
        assertThat(token).isNotNull();
        assertThat(extractedEmail).isEqualTo(email);
    }

    @Test
    @DisplayName("Should validate token with correct user")
    void shouldValidateTokenCorrectly() {
        // Arrange
        String email = "test@example.com";
        String token = underTest.generateToken(email);

        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn(email);

        // Act & Assert
        assertThat(underTest.validateToken(token, userDetails)).isTrue();
    }

    @Test
    @DisplayName("Should fail validation with wrong email")
    void shouldFailValidationWithWrongEmail() {
        // Arrange
        String token = underTest.generateToken("valid@example.com");

        UserDetails userDetails = mock(UserDetails.class);
        when(userDetails.getUsername()).thenReturn("not-valid@example.com");

        // Act & Assert
        assertThat(underTest.validateToken(token, userDetails)).isFalse();
    }

    @Test
    @DisplayName("Should fail validation with expired token")
    void shouldFailValidationWithExpiredToken() {
        // Arrange
        Date issuedAt = new Date(System.currentTimeMillis() - TimeUnit.HOURS.toMillis(2)); // 2h ago.
        Date expiredAt = new Date(System.currentTimeMillis() - TimeUnit.HOURS.toMillis(1)); // 1h ago.

        String email = "test@example.com";

        String expiredToken = Jwts.builder()
                .subject(email)
                .issuedAt(issuedAt)
                .expiration(expiredAt)
                .signWith(Keys.hmacShaKeyFor(Base64.getDecoder().decode(secret)))
                .compact();

        UserDetails userDetails = mock(UserDetails.class);

        // Act & Assert
        assertThrows(ExpiredJwtException.class, () -> {
           underTest.validateToken(expiredToken, userDetails);
        });
    }

}
