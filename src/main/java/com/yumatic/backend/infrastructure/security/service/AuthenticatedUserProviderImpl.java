package com.yumatic.backend.infrastructure.security.service;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.AuthenticatedUserProvider;
import com.yumatic.backend.infrastructure.security.model.UserPrincipal;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedUserProviderImpl implements AuthenticatedUserProvider {

    @Override
    public User getAuthenticatedUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated()) {
            throw new IllegalStateException("No authenticated user found"); // Consider creating custom exception.
        }

        UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
        return principal.getUser();
    }

}
