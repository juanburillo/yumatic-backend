package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.exception.EmailAlreadyExistsException;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.UserService;
import com.yumatic.backend.infrastructure.primary.dto.GetUserResponse;
import com.yumatic.backend.infrastructure.primary.dto.LoginUserRequest;
import com.yumatic.backend.infrastructure.primary.dto.RegisterUserRequest;
import com.yumatic.backend.infrastructure.primary.dto.RegisterUserResponse;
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
                    encodedPassword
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
    @DisplayName("getCurrentUser()")
    class GetCurrentUserTests {
        @Test
        @DisplayName("Should return currently authenticated user")
        void shouldReturnCurrentlyAuthenticatedUser() {
            // Arrange
            User authUser = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    "TestPassword123"
            );

            when(userService.getCurrentUser()).thenReturn(authUser);

            // Act
            GetUserResponse result = underTest.getCurrentUser();

            // Assert
            verify(userService).getCurrentUser();

            assertThat(result)
                    .extracting(GetUserResponse::getId, GetUserResponse::getEmail,  GetUserResponse::getName)
                    .containsExactly(authUser.getId(), authUser.getEmail(), authUser.getName());
        }
    }

    @Nested
    @DisplayName("deleteCurrentUser()")
    class DeleteCurrentUserTests {
        @Test
        @DisplayName("Should delete currently authenticated user")
        void shouldDeleteCurrentlyAuthenticatedUser() {
            // Arrange
            doNothing().when(userService).deleteCurrentUser();

            // Act
            underTest.deleteCurrentUser();

            // Assert
            verify(userService).deleteCurrentUser();
        }
    }

}
