package com.yumatic.backend.infrastructure.security.filter;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.infrastructure.security.model.UserPrincipal;
import com.yumatic.backend.infrastructure.security.service.JwtService;
import io.jsonwebtoken.MalformedJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.io.IOException;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("JwtFilter")
class JwtFilterTest {

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private FilterChain filterChain;

    @Mock
    private JwtService jwtService;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private JwtFilter underTest;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = mock(FilterChain.class);
    }

    @Test
    @DisplayName("Should authenticate user when token is valid")
    void shouldAuthenticateUserWhenTokenIsValid() throws ServletException, IOException {
        // Arrange
        String token = "valid.jwt.token";
        UUID userId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        request.addHeader("Authorization", "Bearer " + token);

        User user = new User(userId, "user@example.com", "Test User", "encodedPassword", (byte) 3, null, false, null, null, null);

        when(jwtService.extractSubject(token)).thenReturn(userId.toString());
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(jwtService.validateToken(token, userId.toString())).thenReturn(true);

        // Act
        underTest.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain).doFilter(request, response);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        assertThat(auth).isNotNull();
        assertThat(auth.getPrincipal())
                .isInstanceOf(UserPrincipal.class)
                .extracting(p -> ((UserPrincipal) p).getUsername())
                .isEqualTo("user@example.com");
    }

    @Test
    @DisplayName("Should not authenticate without token")
    void shouldNotAuthenticateWithoutToken() throws ServletException, IOException {
        // Act
        underTest.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain).doFilter(request, response);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("Should not authenticate with invalid token")
    void shouldNotAuthenticateWithInvalidToken() throws ServletException, IOException {
        // Arrange
        String invalidToken = "invalid.jwt.token";
        UUID userId = UUID.fromString("550e8400-e29b-41d4-a716-446655440000");

        request.addHeader("Authorization", "Bearer " + invalidToken);

        User user = new User(userId, "user@example.com", "Test User", "encodedPassword", (byte) 3, null, false, null, null, null);

        when(jwtService.extractSubject(invalidToken)).thenReturn(userId.toString());
        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(jwtService.validateToken(invalidToken, userId.toString())).thenReturn(false);

        // Act
        underTest.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain).doFilter(request, response);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("Should treat malformed token as unauthenticated")
    void shouldTreatMalformedTokenAsUnauthenticated() throws ServletException, IOException {
        String malformedToken = "not-a-jwt";
        request.addHeader("Authorization", "Bearer " + malformedToken);

        when(jwtService.extractSubject(malformedToken)).thenThrow(new MalformedJwtException("Malformed token"));

        underTest.doFilterInternal(request, response, filterChain);

        verify(filterChain).doFilter(request, response);
        verifyNoInteractions(userRepository);
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    @DisplayName("Should skip authentication if context is already set")
    void shouldSkipAuthenticationIfContextIsAlreadySet() throws ServletException, IOException {
        // Arrange
        Authentication auth = mock(Authentication.class);
        SecurityContextHolder.getContext().setAuthentication(auth);

        request.addHeader("Authorization", "Bearer test.jwt.token");

        // Act
        underTest.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain).doFilter(request, response);

        assertThat(auth).isEqualTo(SecurityContextHolder.getContext().getAuthentication());
    }

    @AfterEach
    void clearContext() {
        SecurityContextHolder.clearContext();
    }

}
