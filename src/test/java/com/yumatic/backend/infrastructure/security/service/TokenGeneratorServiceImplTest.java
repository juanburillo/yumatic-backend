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
public class TokenGeneratorServiceImplTest {

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private TokenGeneratorServiceImpl underTest;

    @Test
    @DisplayName("Should generate token")
    void shouldGenerateToken() {
        // Arrange
        String email = "test@example.com";
        String expectedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";

        when(jwtService.generateToken(email)).thenReturn(expectedToken);

        // Act
        String result = underTest.generateToken(email);

        // Assert
        verify(jwtService).generateToken(email);

        assertThat(result).isEqualTo(expectedToken);
    }

}
