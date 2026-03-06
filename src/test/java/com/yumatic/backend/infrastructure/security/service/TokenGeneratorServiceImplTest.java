package com.yumatic.backend.infrastructure.security.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("TokenGeneratorServiceImpl")
class TokenGeneratorServiceImplTest {

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private TokenGeneratorServiceImpl underTest;

    @Test
    @DisplayName("Should generate token")
    void shouldGenerateToken() {
        // Arrange
        String userId = "550e8400-e29b-41d4-a716-446655440000";
        String expectedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";

        when(jwtService.generateToken(userId)).thenReturn(expectedToken);

        // Act
        String result = underTest.generateToken(userId);

        // Assert
        verify(jwtService).generateToken(userId);

        assertThat(result).isEqualTo(expectedToken);
    }

}
