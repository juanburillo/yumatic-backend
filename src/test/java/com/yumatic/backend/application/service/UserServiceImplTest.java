package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.exception.ActiveSubscriptionException;
import com.yumatic.backend.domain.exception.EmailAlreadyExistsException;
import com.yumatic.backend.domain.exception.InvalidTokenException;
import com.yumatic.backend.domain.exception.UserNotFoundException;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.domain.service.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserServiceImpl")
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoderService passwordEncoder;

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private TokenGeneratorService tokenGenerator;

    @Mock
    private AuthenticatedUserProvider authUserProvider;

    @Mock
    private EmailService emailService;

    @InjectMocks
    private UserServiceImpl underTest;

    @Nested
    @DisplayName("register()")
    class RegisterTests {
        @Test
        @DisplayName("Should register user successfully when email is not taken")
        void shouldRegisterUserSuccessfullyWhenEmailIsNotTaken() {
            // Arrange
            UUID id = UUID.randomUUID();
            String email = "user@example.com";
            String name = "Test User";
            String rawPassword = "TestPassword123";
            String encodedPassword = "$2a$12$Ohz5SrUV4hOO6Il23xsDKONE19EO90YV220r60vGaMJW5XwRiT49y";
            User inputUser = new User(
                    null,
                    email,
                    name,
                    rawPassword,
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
            when(passwordEncoder.encode(rawPassword)).thenReturn(encodedPassword);
            when(userRepository.save(inputUser)).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setId(id);
                return user;
            });

            // Act
            User result = underTest.register(inputUser);

            // Assert
            verify(userRepository).findByEmail(email);
            verify(passwordEncoder).encode(rawPassword);
            verify(userRepository).save(inputUser);
            verify(emailService).sendVerificationEmail(eq(email), any(UUID.class));

            assertThat(result)
                    .isSameAs(inputUser)
                    .satisfies(user -> {
                        assertThat(user.getId()).isEqualTo(id);
                        assertThat(user.getEmail()).isEqualTo(email);
                        assertThat(user.getName()).isEqualTo(name);
                        assertThat(user.getPassword()).isEqualTo(encodedPassword);
                        assertThat(user.getVerificationToken()).isNotNull();
                    });
        }

        @Test
        @DisplayName("Should throw EmailAlreadyExistsException when email is already registered")
        void shouldThrowEmailAlreadyExistsExceptionWhenEmailIsAlreadyRegistered() {
            // Arrange
            String email = "existing@example.com";
            User inputUser = new User(
                    null,
                    email,
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );
            User existingUser = new User(
                    null,
                    email,
                    "Existing User",
                    "TestPassword456",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(userRepository.findByEmail(email)).thenReturn(Optional.of(existingUser));

            // Act & Assert
            assertThatThrownBy(() ->  underTest.register(inputUser))
                    .isInstanceOf(EmailAlreadyExistsException.class)
                    .hasMessage("Email is already in use: " + email);

            verify(userRepository).findByEmail(email);
            verify(passwordEncoder, never()).encode(anyString());
            verify(userRepository, never()).save(any(User.class));
            verify(emailService, never()).sendVerificationEmail(anyString(), any(UUID.class));
        }
    }

    @Nested
    @DisplayName("login()")
    class LoginTests {
        @Test
        @DisplayName("Should return JWT token when credentials are valid")
        void shouldReturnJwtTokenWhenCredentialsAreValid() {
            // Arrange
            UUID id = UUID.randomUUID();
            String email = "user@example.com";
            String password = "TestPassword123";
            String expectedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";
            User user = new User(
                    id,
                    email,
                    "Test User",
                    password,
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            doNothing().when(authenticationService).authenticate(email, password);
            when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));
            when(tokenGenerator.generateToken(id.toString())).thenReturn(expectedToken);

            // Act
            String result = underTest.login(user);

            // Assert
            verify(authenticationService).authenticate(email, password);
            verify(userRepository).findByEmail(email);
            verify(tokenGenerator).generateToken(id.toString());

            assertThat(result)
                    .isNotNull()
                    .isEqualTo(expectedToken);
        }

        @Test
        @DisplayName("Should throw BadCredentialsException when authentication fails")
        void shouldThrowBadCredentialsExceptionWhenAuthenticationFails() {
            // Arrange
            String email = "user@example.com";
            String password = "wrongPassword";
            User user = new User(
                    null,
                    email,
                    "Test User",
                    password,
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            doThrow(new BadCredentialsException("Invalid credentials")).when(authenticationService).authenticate(email, password);

            // Act & Assert
            assertThatThrownBy(() -> underTest.login(user))
                    .isInstanceOf(BadCredentialsException.class)
                    .hasMessage("Invalid credentials");

            verify(authenticationService).authenticate(email, password);
            verify(userRepository, never()).findByEmail(anyString());
            verify(tokenGenerator, never()).generateToken(anyString());
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindByIdTests {
        @Test
        @DisplayName("Should return user when user exists")
        void shouldReturnUserWhenUserExists() {
            // Arrange
            UUID userId = UUID.randomUUID();
            User user = new User(
                    userId,
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(userRepository.findById(userId)).thenReturn(Optional.of(user));

            // Act
            User result = underTest.findById(userId);

            // Assert
            verify(userRepository).findById(userId);

            assertThat(result)
                    .isNotNull()
                    .satisfies(u -> {
                        assertThat(u.getId()).isEqualTo(userId);
                        assertThat(u.getEmail()).isEqualTo(user.getEmail());
                        assertThat(u.getName()).isEqualTo(user.getName());
                    });
        }

        @Test
        @DisplayName("Should throw UserNotFoundException when user does not exist")
        void shouldThrowUserNotFoundExceptionWhenUserDoesNotExist() {
            // Arrange
            UUID nonExistentId = UUID.randomUUID();

            when(userRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> underTest.findById(nonExistentId))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessage("User not found: " + nonExistentId);
        }
    }

    @Nested
    @DisplayName("getAuthenticatedUser()")
    class GetAuthenticatedUserTests {
        @Test
        @DisplayName("Should return authenticated user")
        void shouldReturnAuthenticatedUser() {
            // Arrange
            User authUser = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);

            // Act
            User result = underTest.getAuthenticatedUser();

            // Assert
            verify(authUserProvider).getAuthenticatedUser();

            assertThat(result).isEqualTo(authUser);
        }
    }

    @Nested
    @DisplayName("isUserPro()")
    class IsUserProTests {
        @Test
        @DisplayName("Should return true if user is Pro")
        void shouldReturnTrueIfUserIsPro() {
            // Arrange
            User authUser = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    true,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);

            // Act
            boolean result = underTest.isUserPro();

            // Assert
            verify(authUserProvider).getAuthenticatedUser();

            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return true if user is not Pro")
        void shouldReturnFalseIfUserIsNotPro() {
            // Arrange
            User authUser = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);

            // Act
            boolean result = underTest.isUserPro();

            // Assert
            verify(authUserProvider).getAuthenticatedUser();

            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("updateProfile()")
    class UpdateProfileTests {
        @Test
        @DisplayName("Should update profile email if new email is provided")
        void shouldUpdateProfileEmailIfNewEmailIsProvided() {
            // Arrange
            String currentEmail = "user@example.com";
            String newEmail = "new-email@example.com";
            String name = "Test User";
            User authUser = new User(
                    UUID.randomUUID(),
                    currentEmail,
                    name,
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);
            when(userRepository.findByEmail(newEmail)).thenReturn(Optional.empty());
            when(userRepository.save(authUser)).thenReturn(authUser);

            // Act
            User result = underTest.updateProfile(newEmail, name);

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(userRepository).findByEmail(newEmail);
            verify(userRepository).save(authUser);

            assertThat(result)
                    .extracting(User::getEmail,  User::getName)
                    .containsExactly(newEmail, name);
        }

        @Test
        @DisplayName("Should update profile name if new name is provided")
        void shouldUpdateProfileNameIfNewNameIsProvided() {
            // Arrange
            String email = "user@example.com";
            String currentName = "Test User";
            String newName = "New Name";
            User authUser = new User(
                    UUID.randomUUID(),
                    email,
                    currentName,
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);
            when(userRepository.save(authUser)).thenReturn(authUser);

            // Act
            User result = underTest.updateProfile(email, newName);

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(userRepository).save(authUser);

            assertThat(result)
                    .extracting(User::getEmail,  User::getName)
                    .containsExactly(email, newName);
        }

        @Test
        @DisplayName("Should update profile if new email and name are provided")
        void shouldUpdateProfileIfNewEmailAndNameAreProvided() {
            // Arrange
            String currentEmail = "user@example.com";
            String newEmail = "new-email@example.com";
            String currentName = "Test User";
            String newName = "New Name";
            User authUser = new User(
                    UUID.randomUUID(),
                    currentEmail,
                    currentName,
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);
            when(userRepository.findByEmail(newEmail)).thenReturn(Optional.empty());
            when(userRepository.save(authUser)).thenReturn(authUser);

            // Act
            User result = underTest.updateProfile(newEmail, newName);

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(userRepository).findByEmail(newEmail);
            verify(userRepository).save(authUser);

            assertThat(result)
                    .extracting(User::getEmail,  User::getName)
                    .containsExactly(newEmail, newName);
        }

        @Test
        @DisplayName("Should not update profile if no new email or name are provided")
        void shouldNotUpdateProfileIfNoNewEmailOrNameAreProvided() {
            // Arrange
            String email = "user@example.com";
            String name = "Test User";
            User authUser = new User(
                    UUID.randomUUID(),
                    email,
                    name,
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);

            // Act
            User result = underTest.updateProfile(email, name);

            // Assert
            verify(userRepository, never()).save(any());

            assertThat(result).isEqualTo(authUser);
        }

        @Test
        @DisplayName("Should throw EmailAlreadyExistsExceptionIfNewEmailAlreadyExists")
        void shouldThrowEmailAlreadyExistsExceptionIfNewEmailAlreadyExists() {
            // Arrange
            String currentEmail = "user@example.com";
            String newEmail = "new-email@example.com";
            String name = "Test User";
            User authUser = new User(
                    UUID.randomUUID(),
                    currentEmail,
                    name,
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );
            User existingUser = new User(
                    UUID.randomUUID(),
                    newEmail,
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);
            when(userRepository.findByEmail(newEmail)).thenReturn(Optional.of(existingUser));

            // Act & Assert
            assertThatThrownBy(() -> underTest.updateProfile(newEmail, name))
                    .isInstanceOf(EmailAlreadyExistsException.class)
                    .hasMessage("Email is already in use: " + newEmail);

            verify(authUserProvider).getAuthenticatedUser();
            verify(userRepository).findByEmail(newEmail);
        }
    }

    @Nested
    @DisplayName("updatePassword()")
    class UpdatePasswordTests {
        @Test
        @DisplayName("Should update password if current password is correct")
        void shouldUpdatePasswordIfCurrentPasswordIsCorrect() {
            // Arrange
            String currentPassword = "TestPassword123";
            String newPassword = "NewPassword123";
            String encodedNewPassword = "EncodedNewPassword123";
            User authUser = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    currentPassword,
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);
            when(passwordEncoder.matches(currentPassword, authUser.getPassword())).thenReturn(true);
            when(passwordEncoder.encode(newPassword)).thenReturn(encodedNewPassword);

            // Act
            underTest.updatePassword(currentPassword, newPassword);

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(passwordEncoder).encode(newPassword);
            verify(userRepository).save(authUser);
        }

        @Test
        @DisplayName("Should throw BadCredentialsException if current password is incorrect")
        void shouldThrowBadCredentialsExceptionIfCurrentPasswordIsIncorrect() {
            // Arrange
            String currentPassword = "TestPassword123";
            String wrongPassword = "WrongPassword123";
            String newPassword = "NewPassword123";
            User authUser = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    currentPassword,
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);
            when(passwordEncoder.matches(wrongPassword, authUser.getPassword())).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> underTest.updatePassword(wrongPassword, newPassword))
                    .isInstanceOf(BadCredentialsException.class)
                    .hasMessage("Invalid credentials");
        }
    }

    @Nested
    @DisplayName("deleteAccount()")
    class DeleteAccountTests {
        @Test
        @DisplayName("Should delete account if password is correct")
        void shouldDeleteAccountIfPasswordIsCorrect() {
            // Arrange
            UUID id = UUID.randomUUID();
            String correctPassword = "TestPassword123";
            User authUser = new User(
                    id,
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);
            when(passwordEncoder.matches(correctPassword, authUser.getPassword())).thenReturn(true);
            doNothing().when(userRepository).deleteById(id);

            // Act
            underTest.deleteAccount(correctPassword);

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(userRepository).deleteById(id);
        }

        @Test
        @DisplayName("Should throw BadCredentialsException if password is incorrect")
        void shouldThrowBadCredentialsExceptionIfPasswordIsIncorrect() {
            // Arrange
            UUID id = UUID.randomUUID();
            String incorrectPassword = "WrongPassword987";
            User authUser = new User(
                    id,
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);
            when(passwordEncoder.matches(incorrectPassword, authUser.getPassword())).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> underTest.deleteAccount(incorrectPassword))
                    .isInstanceOf(BadCredentialsException.class)
                    .hasMessage("Invalid credentials");
        }

        @Test
        @DisplayName("Should throw ActiveSubscriptionException if Pro user tries to delete account")
        void shouldThrowActiveSubscriptionExceptionIfProUserTriesToDeleteAccount() {
            // Arrange
            User authUser = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    true,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);

            // Act & Assert
            assertThatThrownBy(() -> underTest.deleteAccount("anyPassword"))
                    .isInstanceOf(ActiveSubscriptionException.class)
                    .hasMessage("Account cannot be deleted since it has an active Pro subscription.");

            verify(authUserProvider).getAuthenticatedUser();
        }
    }

    @Nested
    @DisplayName("hasEnoughTokens()")
    class HasEnoughTokensTests {
        @Test
        @DisplayName("Should return true if user has enough tokens")
        void shouldReturnTrueIfUserHasEnoughTokens() {
            // Arrange
            User authUser = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);

            // Act
            boolean result = underTest.hasGenerationTokens();

            // Assert
            assertThat(result).isTrue();

            verify(authUserProvider).getAuthenticatedUser();
        }

        @Test
        @DisplayName("Should return false if user has not enough tokens")
        void shouldReturnFalseIfUserHasNotEnoughTokens() {
            // Arrange
            User authUser = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 0,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);

            // Act
            boolean result = underTest.hasGenerationTokens();

            // Assert
            assertThat(result).isFalse();

            verify(authUserProvider).getAuthenticatedUser();
        }

        @Test
        @DisplayName("Should reset token count if last generation was not today")
        void shouldResetTokenCountIfLastGenerationDateWasNotToday() {
            // Arrange
            User authUser = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 0,
                    LocalDate.of(2000, 1, 1),
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);

            // Act
            underTest.hasGenerationTokens();

            // Assert
            assertThat(authUser.getGenerationTokens()).isEqualTo((byte) 2);

            verify(authUserProvider).getAuthenticatedUser();
        }

        @Test
        @DisplayName("Should change last generation date on generation")
        void shouldChangeLastGenerationDateOnGeneration() {
            // Arrange
            LocalDate lastGenerationDate = LocalDate.of(2000, 1, 1);

            User authUser = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    lastGenerationDate,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);

            // Act
            underTest.hasGenerationTokens();

            // Assert
            assertThat(authUser.getLastGenerationDate()).isNotEqualTo(lastGenerationDate);

            verify(authUserProvider).getAuthenticatedUser();
        }
    }

    @Nested
    @DisplayName("upgradeToPro()")
    class UpgradeToProTests {
        @Test
        @DisplayName("Should upgrade user to pro and set customer ID")
        void shouldUpgradeUserToProAndSetCustomerId() {
            UUID userId = UUID.randomUUID();
            String customerId = "cus_test_123";
            User user = new User(
                    userId,
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(userRepository.findById(userId)).thenReturn(Optional.of(user));

            underTest.upgradeToPro(userId, customerId);

            verify(userRepository).findById(userId);
            verify(userRepository).save(user);

            assertThat(user.isPro()).isTrue();
            assertThat(user.getCustomerId()).isEqualTo(customerId);
        }

        @Test
        @DisplayName("Should throw UserNotFoundException when user is not found")
        void shouldThrowUserNotFoundExceptionWhenUserIsNotFound() {
            UUID userId = UUID.randomUUID();

            when(userRepository.findById(userId)).thenReturn(Optional.empty());

            assertThatThrownBy(() -> underTest.upgradeToPro(userId, "cus_test_123"))
                    .isInstanceOf(UserNotFoundException.class)
                    .hasMessage("User not found: " + userId);

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should not repeat side effects when the same checkout is processed twice")
        void shouldNotRepeatSideEffectsForSameCheckout() {
            UUID userId = UUID.randomUUID();
            User user = new User(
                    userId, "user@example.com", "Test User", "TestPassword123",
                    (byte) 3, null, true, "cus_test_123", null, null
            );
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));

            underTest.upgradeToPro(userId, "cus_test_123");

            verify(userRepository, never()).save(any());
            verify(emailService, never()).sendWelcomeToProEmail(any());
        }

        @Test
        @DisplayName("Should keep the upgrade when the welcome email fails")
        void shouldKeepUpgradeWhenWelcomeEmailFails() {
            UUID userId = UUID.randomUUID();
            User user = new User(
                    userId, "user@example.com", "Test User", "TestPassword123",
                    (byte) 3, null, false, null, null, null
            );
            when(userRepository.findById(userId)).thenReturn(Optional.of(user));
            doThrow(new RuntimeException("SMTP down")).when(emailService).sendWelcomeToProEmail("user@example.com");

            assertThatCode(() -> underTest.upgradeToPro(userId, "cus_test_123")).doesNotThrowAnyException();

            assertThat(user.isPro()).isTrue();
            assertThat(user.getCustomerId()).isEqualTo("cus_test_123");
            verify(userRepository).save(user);
        }
    }

    @Nested
    @DisplayName("restoreGenerationToken()")
    class RestoreGenerationTokenTests {

        @Test
        @DisplayName("Should restore a token reserved today")
        void shouldRestoreTokenReservedToday() {
            User user = new User(
                    UUID.randomUUID(), "user@example.com", "Test User", "TestPassword123",
                    (byte) 2, LocalDate.now(), false, null, null, null
            );
            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);

            underTest.restoreGenerationToken();

            assertThat(user.getGenerationTokens()).isEqualTo((byte) 3);
            verify(userRepository).save(user);
        }
    }

    @Nested
    @DisplayName("updateSubscriptionStatus()")
    class UpdateSubscriptionStatusTests {

        @Test
        @DisplayName("Should update Pro status when the subscription status changes")
        void shouldUpdateProStatus() {
            User user = new User(
                    UUID.randomUUID(), "user@example.com", "Test User", "TestPassword123",
                    (byte) 3, null, true, "cus_test_123", null, null
            );
            when(userRepository.findByCustomerId("cus_test_123")).thenReturn(Optional.of(user));

            underTest.updateSubscriptionStatus("cus_test_123", false);

            assertThat(user.isPro()).isFalse();
            verify(userRepository).save(user);
        }

        @Test
        @DisplayName("Should ignore an unknown Stripe customer")
        void shouldIgnoreUnknownStripeCustomer() {
            when(userRepository.findByCustomerId("cus_unknown")).thenReturn(Optional.empty());

            underTest.updateSubscriptionStatus("cus_unknown", false);

            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should not write when subscription state is already applied")
        void shouldNotWriteWhenStateIsAlreadyApplied() {
            User user = new User(
                    UUID.randomUUID(), "user@example.com", "Test User", "TestPassword123",
                    (byte) 3, null, false, "cus_test_123", null, null
            );
            when(userRepository.findByCustomerId("cus_test_123")).thenReturn(Optional.of(user));

            underTest.updateSubscriptionStatus("cus_test_123", false);

            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("verifyEmail()")
    class VerifyEmailTests {
        @Test
        @DisplayName("Should clear verification token when token is valid")
        void shouldClearVerificationTokenWhenTokenIsValid() {
            // Arrange
            UUID token = UUID.randomUUID();
            User user = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    token,
                    null
            );
            user.setVerificationTokenExpiresAt(Instant.now().plusSeconds(60));

            when(userRepository.findByVerificationToken(token)).thenReturn(Optional.of(user));

            // Act
            underTest.verifyEmail(token);

            // Assert
            verify(userRepository).findByVerificationToken(token);
            verify(userRepository).save(user);
            assertThat(user.getVerificationToken()).isNull();
            assertThat(user.getVerificationTokenExpiresAt()).isNull();
        }

        @Test
        @DisplayName("Should throw InvalidTokenException when token is invalid")
        void shouldThrowInvalidTokenExceptionWhenTokenIsInvalid() {
            // Arrange
            UUID token = UUID.randomUUID();

            when(userRepository.findByVerificationToken(token)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> underTest.verifyEmail(token))
                    .isInstanceOf(InvalidTokenException.class)
                    .hasMessage("Invalid or expired token.");

            verify(userRepository).findByVerificationToken(token);
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject an expired verification token")
        void shouldRejectExpiredVerificationToken() {
            UUID token = UUID.randomUUID();
            User user = new User(
                    UUID.randomUUID(), "user@example.com", "Test User", "TestPassword123",
                    (byte) 3, null, false, null, token, null
            );
            user.setVerificationTokenExpiresAt(Instant.now().minusSeconds(1));
            when(userRepository.findByVerificationToken(token)).thenReturn(Optional.of(user));

            assertThatThrownBy(() -> underTest.verifyEmail(token))
                    .isInstanceOf(InvalidTokenException.class);

            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("resendVerification()")
    class ResendVerificationTests {
        @Test
        @DisplayName("Should rotate token and send a new verification email")
        void shouldRotateTokenAndSendVerificationEmail() {
            String email = "user@example.com";
            UUID previousToken = UUID.randomUUID();
            User user = new User(
                    UUID.randomUUID(), email, "Test User", "TestPassword123",
                    (byte) 3, null, false, null, previousToken, null
            );
            when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

            underTest.resendVerification(email);

            assertThat(user.getVerificationToken()).isNotEqualTo(previousToken);
            assertThat(user.getVerificationTokenExpiresAt()).isAfter(Instant.now());
            verify(userRepository).save(user);
            verify(emailService).sendVerificationEmail(email, user.getVerificationToken());
        }
    }

    @Nested
    @DisplayName("requestPasswordReset()")
    class RequestPasswordResetTests {
        @Test
        @DisplayName("Should set reset token and send email when email exists")
        void shouldSetResetTokenAndSendEmailWhenEmailExists() {
            // Arrange
            String email = "user@example.com";
            User user = new User(
                    UUID.randomUUID(),
                    email,
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(userRepository.findByEmail(email)).thenReturn(Optional.of(user));

            // Act
            underTest.requestPasswordReset(email);

            // Assert
            verify(userRepository).findByEmail(email);
            verify(userRepository).save(user);
            verify(emailService).sendPasswordResetEmail(eq(email), any(UUID.class));
            assertThat(user.getPasswordResetToken()).isNotNull();
            assertThat(user.getPasswordResetTokenExpiresAt()).isAfter(Instant.now());
        }

        @Test
        @DisplayName("Should do nothing when email does not exist")
        void shouldDoNothingWhenEmailDoesNotExist() {
            // Arrange
            String email = "nonexistent@example.com";

            when(userRepository.findByEmail(email)).thenReturn(Optional.empty());

            // Act
            underTest.requestPasswordReset(email);

            // Assert
            verify(userRepository).findByEmail(email);
            verify(userRepository, never()).save(any());
            verify(emailService, never()).sendPasswordResetEmail(anyString(), any(UUID.class));
        }
    }

    @Nested
    @DisplayName("resetPassword()")
    class ResetPasswordTests {
        @Test
        @DisplayName("Should encode and set new password and clear token when token is valid")
        void shouldEncodeAndSetNewPasswordAndClearTokenWhenTokenIsValid() {
            // Arrange
            UUID token = UUID.randomUUID();
            String newPassword = "NewPassword123";
            String encodedNewPassword = "EncodedNewPassword123";
            User user = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    "OldPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    token
            );
            user.setPasswordResetTokenExpiresAt(Instant.now().plusSeconds(60));

            when(userRepository.findByPasswordResetToken(token)).thenReturn(Optional.of(user));
            when(passwordEncoder.encode(newPassword)).thenReturn(encodedNewPassword);

            // Act
            underTest.resetPassword(token, newPassword);

            // Assert
            verify(userRepository).findByPasswordResetToken(token);
            verify(passwordEncoder).encode(newPassword);
            verify(userRepository).save(user);
            assertThat(user.getPassword()).isEqualTo(encodedNewPassword);
            assertThat(user.getPasswordResetToken()).isNull();
            assertThat(user.getPasswordResetTokenExpiresAt()).isNull();
        }

        @Test
        @DisplayName("Should throw InvalidTokenException when token is invalid")
        void shouldThrowInvalidTokenExceptionWhenTokenIsInvalid() {
            // Arrange
            UUID token = UUID.randomUUID();

            when(userRepository.findByPasswordResetToken(token)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> underTest.resetPassword(token, "NewPassword123"))
                    .isInstanceOf(InvalidTokenException.class)
                    .hasMessage("Invalid or expired token.");

            verify(userRepository).findByPasswordResetToken(token);
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Should reject an expired password reset token")
        void shouldRejectExpiredPasswordResetToken() {
            UUID token = UUID.randomUUID();
            User user = new User(
                    UUID.randomUUID(), "user@example.com", "Test User", "OldPassword123",
                    (byte) 3, null, false, null, null, token
            );
            user.setPasswordResetTokenExpiresAt(Instant.now().minusSeconds(1));
            when(userRepository.findByPasswordResetToken(token)).thenReturn(Optional.of(user));

            assertThatThrownBy(() -> underTest.resetPassword(token, "NewPassword123"))
                    .isInstanceOf(InvalidTokenException.class);

            verify(passwordEncoder, never()).encode(anyString());
            verify(userRepository, never()).save(any());
        }
    }

}
