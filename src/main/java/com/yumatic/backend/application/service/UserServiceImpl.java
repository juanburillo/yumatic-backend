package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.exception.EmailAlreadyExistsException;
import com.yumatic.backend.domain.exception.InvalidCredentialsException;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.domain.service.UserService;
import com.yumatic.backend.infrastructure.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Implementation of the {@link UserService} interface. This service handles the business logic
 * related to user management and interacts with the {@link UserRepository} for data access.
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final UserRepository repository;

    private final BCryptPasswordEncoder passwordEncoder;

    /**
     * Registers a new user by first checking for email uniqueness, encoding the password,
     * and then saving the user to the database.
     *
     * @param user the {@link User} object containing registration data.
     * @return the saved {@link User} object.
     * @throws EmailAlreadyExistsException if the email is already registered.
     */
    @Override
    public User register(User user) {
        if (repository.findByEmail(user.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException(user.getEmail());
        }

        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return repository.save(user);
    }

    /**
     * Authenticates the user using Spring Security and returns a JWT token
     * if authentication succeeds.
     *
     * @param user the {@link User} object containing email and password.
     * @return a signed JWT token for the authenticated user.
     * @throws InvalidCredentialsException if authentication fails.
     */
    @Override
    public String login(User user) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword())
            );
            return jwtService.generateToken(user.getEmail()); // Generates token with email as subject.
        } catch (AuthenticationException e) {
            throw new InvalidCredentialsException();
        }
    }

}
