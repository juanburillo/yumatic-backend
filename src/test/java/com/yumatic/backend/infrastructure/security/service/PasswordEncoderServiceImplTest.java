package com.yumatic.backend.infrastructure.security.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("PasswordEncoderServiceImpl")
class PasswordEncoderServiceImplTest {

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private PasswordEncoderServiceImpl underTest;

    @Test
    @DisplayName("Should encode password")
    void shouldEncodePassword() {
        // Arrange
        String rawPassword = "TestPassword123";
        String encodedPassword = "$2a$12$Ohz5SrUV4hOO6Il23xsDKONE19EO90YV220r60vGaMJW5XwRiT49y";

        when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);

        // Act
        String result = underTest.encode(rawPassword);

        // Assert
        verify(passwordEncoder).encode(rawPassword);

        assertThat(result).isEqualTo(encodedPassword);
    }

    @Test
    @DisplayName("Should return true if raw password matches encoded password")
    void shouldReturnTrueIfRawPasswordMatchesEncodedPassword() {
        // Arrange
        String rawPassword = "TestPassword123";
        String encodedPassword = "$2a$12$Ohz5SrUV4hOO6Il23xsDKONE19EO90YV220r60vGaMJW5XwRiT49y";

        when(passwordEncoder.matches(rawPassword, encodedPassword)).thenReturn(true);

        // Act
        boolean result = underTest.matches(rawPassword, encodedPassword);

        // Assert
        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Should return false if raw password does not match encoded password")
    void shouldReturnFalseIfRawPasswordDoesNotMatchEncodedPassword() {
        // Arrange
        String rawPassword = "WrongPassword987";
        String encodedPassword = "$2a$12$Ohz5SrUV4hOO6Il23xsDKONE19EO90YV220r60vGaMJW5XwRiT49y";

        when(passwordEncoder.matches(rawPassword, encodedPassword)).thenReturn(false);

        // Act
        boolean result = underTest.matches(rawPassword, encodedPassword);

        // Assert
        assertThat(result).isFalse();
    }

}
