package com.yumatic.backend.infrastructure.security.filter;

import com.yumatic.backend.infrastructure.security.service.JwtService;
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
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.io.IOException;
import java.util.List;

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
    private UserDetailsService userDetailsService;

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
        String userId = "550e8400-e29b-41d4-a716-446655440000";

        request.addHeader("Authorization", "Bearer " + token);

        UserDetails userDetails = mock(UserDetails.class);

        when(jwtService.extractSubject(token)).thenReturn(userId);
        when(userDetailsService.loadUserByUsername(userId)).thenReturn(userDetails);
        when(jwtService.validateToken(token, userId)).thenReturn(true);
        when(userDetails.getAuthorities()).thenReturn(List.of());

        // Act
        underTest.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain).doFilter(request, response);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();

        assertThat(auth).isNotNull();
        assertThat(auth.getPrincipal()).isEqualTo(userDetails);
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
        String userId = "550e8400-e29b-41d4-a716-446655440000";

        request.addHeader("Authorization", "Bearer " + invalidToken);

        UserDetails userDetails = mock(UserDetails.class);

        when(jwtService.extractSubject(invalidToken)).thenReturn(userId);
        when(userDetailsService.loadUserByUsername(userId)).thenReturn(userDetails);
        when(jwtService.validateToken(invalidToken, userId)).thenReturn(false);

        // Act
        underTest.doFilterInternal(request, response, filterChain);

        // Assert
        verify(filterChain).doFilter(request, response);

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
