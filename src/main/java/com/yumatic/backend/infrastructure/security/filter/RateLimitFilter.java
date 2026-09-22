package com.yumatic.backend.infrastructure.security.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE + 20)
public class RateLimitFilter extends OncePerRequestFilter {

    private static final Map<String, Policy> POLICIES = Map.of(
            "POST /api/auth/login", new Policy(10, Duration.ofMinutes(1)),
            "POST /api/auth/register", new Policy(5, Duration.ofHours(1)),
            "POST /api/auth/forgot-password", new Policy(5, Duration.ofHours(1)),
            "POST /api/auth/reset-password", new Policy(10, Duration.ofHours(1)),
            "POST /api/auth/resend-verification", new Policy(5, Duration.ofHours(1)),
            "POST /api/recipes/generate", new Policy(10, Duration.ofMinutes(1))
    );

    private final ConcurrentHashMap<String, Window> windows = new ConcurrentHashMap<>();
    private final AtomicLong requestCount = new AtomicLong();

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String route = request.getMethod() + " " + request.getRequestURI();
        Policy policy = POLICIES.get(route);
        if (policy == null) {
            filterChain.doFilter(request, response);
            return;
        }

        long now = System.currentTimeMillis();
        String key = route + "|" + clientAddress(request);
        Window window = windows.compute(key, (ignored, current) -> {
            if (current == null || now >= current.expiresAt()) {
                return new Window(1, now + policy.window().toMillis());
            }
            return new Window(current.count() + 1, current.expiresAt());
        });

        if ((requestCount.incrementAndGet() & 1023) == 0) {
            windows.entrySet().removeIf(entry -> now >= entry.getValue().expiresAt());
        }

        if (window.count() > policy.limit()) {
            long retryAfter = Math.max(1, (window.expiresAt() - now + 999) / 1000);
            response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
            response.setHeader("Retry-After", Long.toString(retryAfter));
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"message\":\"Too many requests. Try again later.\"}");
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String clientAddress(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",", 2)[0].trim();
        }
        return request.getRemoteAddr();
    }

    private record Policy(int limit, Duration window) {}

    private record Window(int count, long expiresAt) {}
}
