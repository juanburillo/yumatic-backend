package com.yumatic.backend.infrastructure.security.filter;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.infrastructure.security.model.UserPrincipal;
import com.yumatic.backend.infrastructure.security.service.JwtService;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    /**
     * Called automatically by Spring Security for every request.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String token = extractTokenFromRequest(request);

        if (token != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            try {
                authenticateUser(token, request);
            } catch (JwtException | IllegalArgumentException ignored) {
                SecurityContextHolder.clearContext();
            }
        }

        filterChain.doFilter(request, response);
    }

    private String extractTokenFromRequest(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");

        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            // Remove "Bearer " prefix to get just the token.
            return authHeader.substring("Bearer ".length());
        }

        return null;
    }

    /**
     * Validates the JWT and authenticates the user if token is valid.
     */
    private void authenticateUser(String token, HttpServletRequest request) {
        String userId = jwtService.extractSubject(token);

        if (userId != null) {
            User user = userRepository.findById(UUID.fromString(userId)).orElse(null);

            if (user != null && jwtService.validateToken(token, userId)) {
                setAuthenticationContext(new UserPrincipal(user), request);
            }
        }
    }

    /**
     * Creates and sets the authentication object in Spring Security's context.
     * This tells Spring Security that the user is authenticated for this request.
     */
    private void setAuthenticationContext(UserDetails userDetails, HttpServletRequest request) {
        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities()
        );

        // Add request details (IP address, session info, etc.).
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

        // Set the authentication in Spring Security's context.
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getServletPath();
        return path.startsWith("/api/auth")
                || path.startsWith("/api/stripe/webhook")
                || path.equals("/actuator/health");
    }

}
