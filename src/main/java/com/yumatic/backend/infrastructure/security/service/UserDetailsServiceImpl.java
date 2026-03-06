package com.yumatic.backend.infrastructure.security.service;

import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.infrastructure.security.model.UserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UserRepository repository;

    @Override
    public UserDetails loadUserByUsername(String userId) throws UsernameNotFoundException {
        // Use userId instead of username.
        UUID id = UUID.fromString(userId);
        User user = repository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("User not found with id: " + userId));
        return new UserPrincipal(user);
    }

}
