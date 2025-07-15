package com.yumatic.backend.infrastructure.security.service;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.AuthenticatedUserProvider;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedUserProviderImpl implements AuthenticatedUserProvider {

    @Override
    public User getAuthenticatedUser() {
        return (User) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

}
