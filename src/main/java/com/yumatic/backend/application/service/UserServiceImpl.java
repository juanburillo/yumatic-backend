package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.exception.EmailAlreadyExistsException;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.domain.service.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoderService passwordEncoder;
    private final AuthenticationService authenticationService;
    private final TokenGeneratorService tokenGenerator;
    private final AuthenticatedUserProvider authUserProvider;

    @Override
    public User register(User user) {
        // Check if email is already registered.
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException(user.getEmail());
        }

        // Encode the password and save it in the database.
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return userRepository.save(user);
    }

    @Override
    public String login(User user) {
        // Validate user credentials.
        authenticationService.authenticate(user.getEmail(), user.getPassword());

        // Generate an authentication token with the user's email as a subject.
        return tokenGenerator.generateToken(user.getEmail());
    }

    @Override
    public User getCurrentUser() {
        return authUserProvider.getAuthenticatedUser();
    }

    @Override
    public void deleteCurrentUser(String password) {
        User user = authUserProvider.getAuthenticatedUser();

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        userRepository.deleteById(user.getId());
    }

}
