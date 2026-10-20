package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.exception.ActiveSubscriptionException;
import com.yumatic.backend.domain.exception.EmailAlreadyExistsException;
import com.yumatic.backend.domain.exception.InvalidTokenException;
import com.yumatic.backend.domain.exception.UserNotFoundException;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.domain.service.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoderService passwordEncoder;
    private final AuthenticationService authenticationService;
    private final TokenGeneratorService tokenGenerator;
    private final AuthenticatedUserProvider authUserProvider;
    private final EmailService emailService;

    // Constants.
    private static final int FREE_DAILY_GENERATION_TOKENS = 3;
    private static final Duration VERIFICATION_TOKEN_TTL = Duration.ofHours(24);
    private static final Duration PASSWORD_RESET_TOKEN_TTL = Duration.ofHours(1);

    @Override
    @Transactional
    public User register(User user) {
        // Check if email is already registered.
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new EmailAlreadyExistsException(user.getEmail());
        }

        // Encode the password.
        user.setPassword(passwordEncoder.encode(user.getPassword()));

        // Set the verification token, save the user and send an email.
        UUID verificationToken = UUID.randomUUID();
        user.setVerificationToken(verificationToken);
        user.setVerificationTokenExpiresAt(Instant.now().plus(VERIFICATION_TOKEN_TTL));
        User registeredUser = userRepository.save(user);
        emailService.sendVerificationEmail(registeredUser.getEmail(), verificationToken);

        return registeredUser;
    }

    @Override
    public String login(User user) {
        // Validate user credentials.
        authenticationService.authenticate(user.getEmail(), user.getPassword());

        // Generate an authentication token with the user's userId as the subject.
        User savedUser = userRepository.findByEmail(user.getEmail())
                .orElseThrow(() -> new BadCredentialsException("Invalid credentials"));
        return tokenGenerator.generateToken(savedUser.getId().toString());
    }

    @Override
    public User findById(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
    }

    @Override
    public User getAuthenticatedUser() {
        return authUserProvider.getAuthenticatedUser();
    }

    @Override
    public boolean isUserPro() {
        return authUserProvider.getAuthenticatedUser().isPro();
    }

    @Override
    public User updateProfile(String email, String name) {
        User user = authUserProvider.getAuthenticatedUser();
        String userEmail = user.getEmail();
        String userName = user.getName();

        if (!email.equals(userEmail)) {
            if (userRepository.findByEmail(email).isPresent()) {
                throw new EmailAlreadyExistsException(email);
            }
            user.setEmail(email);
        }

        if (!name.equals(userName)) {
            user.setName(name);
        }

        if (email.equals(userEmail) && name.equals(userName)) {
            return user;
        } else {
            return userRepository.save(user);
        }
    }

    @Override
    public void updatePassword(String currentPassword,  String newPassword) {
        User user = authUserProvider.getAuthenticatedUser();

        if (!passwordEncoder.matches(currentPassword, user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    @Override
    public void deleteAccount(String password) {
        User user = authUserProvider.getAuthenticatedUser();

        if (user.isPro()) {
            throw new ActiveSubscriptionException();
        }

        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new BadCredentialsException("Invalid credentials");
        }

        userRepository.deleteById(user.getId());
    }

    @Override
    public boolean hasGenerationTokens() {
        User user = authUserProvider.getAuthenticatedUser();

        if (user.getLastGenerationDate() != null) {
            LocalDate today = LocalDate.now();
            LocalDate lastGenerationDate = user.getLastGenerationDate();

            // Check if generation token count should be restarted.
            if (!today.equals(lastGenerationDate)) {
                user.setGenerationTokens((byte) FREE_DAILY_GENERATION_TOKENS);
            }
        }

        // Check if user has enough generation tokens.
        if (user.getGenerationTokens() > 0) {
            user.setGenerationTokens((byte) (user.getGenerationTokens() - 1));
            user.setLastGenerationDate(LocalDate.now());
            userRepository.save(user);
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void restoreGenerationToken() {
        User user = authUserProvider.getAuthenticatedUser();
        if (LocalDate.now().equals(user.getLastGenerationDate())
                && user.getGenerationTokens() < FREE_DAILY_GENERATION_TOKENS) {
            user.setGenerationTokens((byte) (user.getGenerationTokens() + 1));
            userRepository.save(user);
        }
    }

    @Override
    public void upgradeToPro(UUID userId, String customerId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));

        if (user.isPro() && customerId.equals(user.getCustomerId())) {
            return;
        }

        boolean newlyUpgraded = !user.isPro();
        user.setPro(true);
        user.setCustomerId(customerId);

        userRepository.save(user);
        if (newlyUpgraded) {
            // The user has already paid: a failed welcome email must not roll back the upgrade.
            try {
                emailService.sendWelcomeToProEmail(user.getEmail());
            } catch (RuntimeException e) {
                log.error("Failed to send welcome to Pro email to user {}", userId, e);
            }
        }
    }

    @Override
    public void updateSubscriptionStatus(String customerId, boolean isPro) {
        userRepository.findByCustomerId(customerId).ifPresent(user -> {
            if (user.isPro() != isPro) {
                user.setPro(isPro);
                userRepository.save(user);
            }
        });
    }

    @Override
    public void verifyEmail(UUID token) {
        User user = userRepository.findByVerificationToken(token)
                .orElseThrow(InvalidTokenException::new);

        if (isExpired(user.getVerificationTokenExpiresAt())) {
            throw new InvalidTokenException();
        }

        // A null verification token means that the user is verified.
        user.setVerificationToken(null);
        user.setVerificationTokenExpiresAt(null);
        userRepository.save(user);
    }

    @Override
    @Transactional
    public void resendVerification(String email) {
        userRepository.findByEmail(email)
                .filter(user -> user.getVerificationToken() != null)
                .ifPresent(user -> {
                    UUID token = UUID.randomUUID();
                    user.setVerificationToken(token);
                    user.setVerificationTokenExpiresAt(Instant.now().plus(VERIFICATION_TOKEN_TTL));
                    userRepository.save(user);
                    emailService.sendVerificationEmail(email, token);
                });
    }

    @Override
    @Transactional
    public void requestPasswordReset(String email) {
        // ifPresent intentionally avoids leaking whether an email exists.
        userRepository.findByEmail(email).ifPresent(user -> {
            UUID token = UUID.randomUUID();
            user.setPasswordResetToken(token);
            user.setPasswordResetTokenExpiresAt(Instant.now().plus(PASSWORD_RESET_TOKEN_TTL));
            userRepository.save(user);
            emailService.sendPasswordResetEmail(email, token);
        });
    }

    @Override
    public void resetPassword(UUID token, String newPassword) {
        User user = userRepository.findByPasswordResetToken(token)
                .orElseThrow(InvalidTokenException::new);

        if (isExpired(user.getPasswordResetTokenExpiresAt())) {
            throw new InvalidTokenException();
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        user.setPasswordResetToken(null);
        user.setPasswordResetTokenExpiresAt(null);
        userRepository.save(user);
    }

    private boolean isExpired(Instant expiresAt) {
        return expiresAt == null || !expiresAt.isAfter(Instant.now());
    }

}
