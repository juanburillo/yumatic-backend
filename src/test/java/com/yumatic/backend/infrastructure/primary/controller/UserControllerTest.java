package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.exception.EmailAlreadyExistsException;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.UserService;
import com.yumatic.backend.infrastructure.primary.dto.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserController")
class UserControllerTest {

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController underTest;

    @Nested
    @DisplayName("register()")
    class RegisterTests {
        @Test
        @DisplayName("Should register user correctly when email is not in use")
        void shouldRegisterUserCorrectlyWhenEmailIsNotInUse() {
            // Arrange
            UUID id = UUID.randomUUID();
            String email = "user@example.com";
            String name = "Test User";
            String password = "TestPassword123";
            String encodedPassword = "$2a$12$Ohz5SrUV4hOO6Il23xsDKONE19EO90YV220r60vGaMJW5XwRiT49y";

            RegisterUserRequest request = new RegisterUserRequest(
                    email,
                    name,
                    password
            );

            User user = new User(
                    id,
                    email,
                    name,
                    encodedPassword,
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(userService.register(any(User.class))).thenReturn(user);

            // Act
            RegisterUserResponse result = underTest.register(request);

            // Assert
            verify(userService).register(any(User.class));

            assertThat(result)
                    .isNotNull()
                    .extracting(
                            RegisterUserResponse::getId,
                            RegisterUserResponse::getEmail,
                            RegisterUserResponse::getName,
                            RegisterUserResponse::getPassword
                    )
                    .containsExactly(id, email, name, encodedPassword);
        }

        @Test
        @DisplayName("Should fail registration when email already exists")
        void shouldFailRegistrationWhenEmailAlreadyExists() {
            // Arrange
            String email = "already-exists@example.com";

            RegisterUserRequest request = new RegisterUserRequest(
                    email,
                    "Test User",
                    "TestPassword123"
            );

            when(userService.register(any(User.class))).thenThrow(new EmailAlreadyExistsException(email));

            // Act & Assert
            assertThatThrownBy(() -> underTest.register(request))
                    .isInstanceOf(EmailAlreadyExistsException.class)
                    .hasMessage("Email is already in use: " + email);

            verify(userService).register(any(User.class));
        }
    }

    @Nested
    @DisplayName("login()")
    class LoginTests {
        @Test
        @DisplayName("Should login successfully")
        void shouldLoginSuccessfully() {
            // Arrange
            LoginUserRequest request = new LoginUserRequest("user@example.com", "TestPassword123");
            String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";

            when(userService.login(any(User.class))).thenReturn(token);

            // Act
            String result = underTest.login(request);

            // Assert
            verify(userService).login(any(User.class));

            assertThat(result).isEqualTo(token);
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

            when(userService.getAuthenticatedUser()).thenReturn(authUser);

            // Act
            GetUserResponse result = underTest.getAuthenticatedUser();

            // Assert
            verify(userService).getAuthenticatedUser();

            assertThat(result)
                    .extracting(GetUserResponse::getId, GetUserResponse::getEmail, GetUserResponse::getName)
                    .containsExactly(authUser.getId(), authUser.getEmail(), authUser.getName());
        }
    }

    @Nested
    @DisplayName("isUserPro()")
    class IsUserProTests {
        @Test
        @DisplayName("Should return true if user is Pro")
        void shouldReturnTrueIfUserIsPro() {
            when(userService.isUserPro()).thenReturn(true);

            boolean result = underTest.isUserPro();

            verify(userService).isUserPro();
            assertThat(result).isTrue();
        }

        @Test
        @DisplayName("Should return false if user is not Pro")
        void shouldReturnFalseIfUserIsNotPro() {
            when(userService.isUserPro()).thenReturn(false);

            boolean result = underTest.isUserPro();

            verify(userService).isUserPro();
            assertThat(result).isFalse();
        }
    }

    @Nested
    @DisplayName("updateProfile()")
    class UpdateProfileTests {
        @Test
        @DisplayName("Should update profile")
        void shouldUpdateProfile() {
            // Arrange
            String email = "CurrentPassword123";
            String name = "NewPassword123";
            UpdateUserProfileRequest request = new UpdateUserProfileRequest(email, name);

            User updatedUser = new User(
                    null,
                    email,
                    name,
                    null,
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(userService.updateProfile(email, name)).thenReturn(updatedUser);

            // Act
            UpdateUserProfileResponse result = underTest.updateProfile(request);

            // Assert
            verify(userService).updateProfile(email, name);

            assertThat(result)
                    .extracting(UpdateUserProfileResponse::getEmail, UpdateUserProfileResponse::getName)
                    .containsExactly(email, name);
        }
    }

    @Nested
    @DisplayName("updatePassword()")
    class UpdatePasswordTests {
        @Test
        @DisplayName("Should update password")
        void shouldUpdatePassword() {
            // Arrange
            String currentPassword = "CurrentPassword123";
            String newPassword = "NewPassword123";
            UpdateUserPasswordRequest request = new UpdateUserPasswordRequest(currentPassword, newPassword);

            doNothing().when(userService).updatePassword(currentPassword, newPassword);

            // Act
            underTest.updatePassword(request);

            // Assert
            verify(userService).updatePassword(currentPassword, newPassword);
        }
    }

    @Nested
    @DisplayName("deleteAccount()")
    class DeleteAccountTests {
        @Test
        @DisplayName("Should delete account")
        void shouldDeleteCurrentlyAuthenticatedUser() {
            // Arrange
            String password = "TestPassword123";
            DeleteUserRequest request = new DeleteUserRequest(password);

            doNothing().when(userService).deleteAccount(password);

            // Act
            underTest.deleteAccount(request);

            // Assert
            verify(userService).deleteAccount(password);
        }
    }

    @Nested
    @DisplayName("verifyEmail()")
    class VerifyEmailTests {
        @Test
        @DisplayName("Should verify email")
        void shouldVerifyEmail() {
            // Arrange
            UUID token = UUID.randomUUID();

            doNothing().when(userService).verifyEmail(token);

            // Act
            underTest.verifyEmail(token);

            // Assert
            verify(userService).verifyEmail(token);
        }
    }

    @Nested
    @DisplayName("requestPasswordReset()")
    class RequestPasswordResetTests {
        @Test
        @DisplayName("Should request password reset")
        void shouldRequestPasswordReset() {
            // Arrange
            String email = "user@example.com";

            doNothing().when(userService).requestPasswordReset(email);

            // Act
            underTest.requestPasswordReset(email);

            // Assert
            verify(userService).requestPasswordReset(email);
        }
    }

    @Nested
    @DisplayName("resetPassword()")
    class ResetPasswordTests {
        @Test
        @DisplayName("Should reset password")
        void shouldResetPassword() {
            // Arrange
            UUID token = UUID.randomUUID();
            String newPassword = "NewPassword123";
            ResetPasswordRequest request = new ResetPasswordRequest(token, newPassword);

            doNothing().when(userService).resetPassword(token, newPassword);

            // Act
            underTest.resetPassword(request);

            // Assert
            verify(userService).resetPassword(token, newPassword);
        }
    }

}
