package com.yumatic.backend.infrastructure.security.service;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.infrastructure.security.model.UserPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("AuthenticatedUserProviderImpl")
class AuthenticatedUserProviderImplTest {

    private final AuthenticatedUserProviderImpl underTest = new AuthenticatedUserProviderImpl();

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    @Test
    @DisplayName("Should return authenticated user from SecurityContext")
    void shouldReturnAuthenticatedUserFromSecurityContext() {
        // Arrange
        User user = new User(
                UUID.randomUUID(),
                "user@example.com",
                "Test User",
                "TestPassword123",
                (byte) 3,
                null,
                false,
                null,
                null,
                null
        );

        UserPrincipal userPrincipal = new UserPrincipal(user);

        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(userPrincipal, null, userPrincipal.getAuthorities());

        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Act
        User result = underTest.getAuthenticatedUser();

        // Assert
        assertThat(result).isEqualTo(user);
    }

    @Test
    @DisplayName("Should throw IllegalStateException if no user is authenticated")
    void shouldThrowIllegalStateExceptionIfNoUserIsAuthenticated() {
        // Act & Assert
        assertThatThrownBy(underTest::getAuthenticatedUser)
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("No authenticated user found");
    }

}
