package com.yumatic.backend.infrastructure.security.service;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthenticationServiceImpl")
public class AuthenticationServiceImplTest {

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthenticationServiceImpl underTest;

    @Test
    @DisplayName("Should authenticate successfully when credentials are valid")
    void shouldAuthenticateSuccessfullyWhenCredentialsAreValid() {
        // Arrange
        String email = "test@example.com";
        String password = "TestPassword123";

        when(authenticationManager.authenticate(any())).thenReturn(null);

        // Act & Assert
        assertDoesNotThrow(() -> underTest.authenticate(email, password));

        verify(authenticationManager).authenticate(
                new UsernamePasswordAuthenticationToken(email, password)
        );
    }

    @Test
    @DisplayName("Should throw BadCredentialsException when authentication fails")
    void shouldThrowBadCredentialsExceptionWhenAuthenticationFails() {
        // Arrange
        String email = "test@example.com";
        String password = "invalidPassword123";

        when(authenticationManager.authenticate(any())).thenThrow(BadCredentialsException.class);

        // Act
        assertThatThrownBy(() -> underTest.authenticate(email, password))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Invalid credentials");
    }

}
