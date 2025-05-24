package com.yumatic.backend.infrastructure.config.filter;

import com.yumatic.backend.infrastructure.security.JwtService;
import com.yumatic.backend.infrastructure.security.UserDetailsServiceImpl;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * A custom filter that intercepts each request once to:
 * <li> Extract the JWT from the Authorization header.
 * <li> Validate the token and extract the user's email.
 * <li> Load the user details and set the authentication context if valid.
 */
@Component
@RequiredArgsConstructor
public class JwtFilter extends OncePerRequestFilter {

    private final JwtService jwtService;

    private final ApplicationContext context;

    /**
     * Intercepts each HTTP request to validate JWT and set authentication context.
     *
     * @param request the HTTP request.
     * @param response the HTTP response
     * @param filterChain the filter chain.
     * @throws ServletException if an error occurs during filtering.
     * @throws IOException if an I/O error occurs.
     */
    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        // Extract the Authorization header.
        String authHeader = request.getHeader("Authorization");
        String token = null;
        String email = null;

        // Check if the header is valid and starts with "Bearer ", which means it comes with a token.
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            token = authHeader.substring(7); // Remove "Bearer " prefix.
            email = jwtService.extractEmail(token); // Extract email from token.
        }

        // If email is found and user is not already authenticated.
        if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // Load user details using the email.
            UserDetails userDetails = context.getBean(UserDetailsServiceImpl.class).loadUserByUsername(email);

            // Validate the token.
            if (jwtService.validateToken(token, userDetails)) {
                // Create an authentication token and set it in the context.
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        // Continue the filter chain.
        filterChain.doFilter(request, response);
    }

}
