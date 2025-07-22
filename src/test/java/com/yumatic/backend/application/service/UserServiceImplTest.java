package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.exception.EmailAlreadyExistsException;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
import com.yumatic.backend.domain.service.AuthenticatedUserProvider;
import com.yumatic.backend.domain.service.AuthenticationService;
import com.yumatic.backend.domain.service.PasswordEncoderService;
import com.yumatic.backend.domain.service.TokenGeneratorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserServiceImpl")
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoderService passwordEncoderService;

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private TokenGeneratorService tokenGeneratorService;

    @Mock
    private AuthenticatedUserProvider authUserProvider;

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
                    rawPassword
            );

            when(userRepository.findByEmail(email)).thenReturn(Optional.empty());
            when(passwordEncoderService.encode(rawPassword)).thenReturn(encodedPassword);
            when(userRepository.save(inputUser)).thenAnswer(invocation -> {
                User user = invocation.getArgument(0);
                user.setId(id);
                return user;
            });

            // Act
            User result = underTest.register(inputUser);

            // Assert
            verify(userRepository).findByEmail(email);
            verify(passwordEncoderService).encode(rawPassword);
            verify(userRepository).save(inputUser);

            assertThat(result)
                    .isSameAs(inputUser)
                    .satisfies(user -> {
                        assertThat(user.getId()).isEqualTo(id);
                        assertThat(user.getEmail()).isEqualTo(email);
                        assertThat(user.getName()).isEqualTo(name);
                        assertThat(user.getPassword()).isEqualTo(encodedPassword);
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
                    "TestPassword123"
            );
            User existingUser = new User(
                    null,
                    email,
                    "Existing User",
                    "TestPassword456"
            );

            when(userRepository.findByEmail(email)).thenReturn(Optional.of(existingUser));

            // Act & Assert
            assertThatThrownBy(() ->  underTest.register(inputUser))
                    .isInstanceOf(EmailAlreadyExistsException.class)
                    .hasMessage("Email is already in use: " + email);

            verify(userRepository).findByEmail(email);
            verify(passwordEncoderService, never()).encode(anyString());
            verify(userRepository, never()).save(any(User.class));
        }
    }

    @Nested
    @DisplayName("login()")
    class LoginTests {
        @Test
        @DisplayName("Should return JWT token when credentials are valid")
        void shouldReturnJwtTokenWhenCredentialsAreValid() {
            // Arrange
            String email = "user@example.com";
            String password = "TestPassword123";
            String expectedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";
            User user = new User(
                    null,
                    email,
                    "Test User",
                    password
            );

            doNothing().when(authenticationService).authenticate(email, password);
            when(tokenGeneratorService.generateToken(email)).thenReturn(expectedToken);

            // Act
            String result = underTest.login(user);

            // Assert
            verify(authenticationService).authenticate(email, password);
            verify(tokenGeneratorService).generateToken(email);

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
                    password
            );

            doThrow(new BadCredentialsException("Invalid credentials")).when(authenticationService).authenticate(email, password);

            // Act & Assert
            assertThatThrownBy(() -> underTest.login(user))
                    .isInstanceOf(BadCredentialsException.class)
                    .hasMessage("Invalid credentials");

            verify(authenticationService).authenticate(email, password);
            verify(tokenGeneratorService, never()).generateToken(anyString());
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

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);

            // Act
            User result = underTest.getCurrentUser();

            // Assert
            verify(authUserProvider).getAuthenticatedUser();

            assertThat(result).isEqualTo(authUser);
        }
    }

    @Nested
    @DisplayName("deleteCurrentUser()")
    class DeleteCurrentUserTests {
        @Test
        @DisplayName("Should delete currently authenticated user")
        void shouldDeleteCurrentlyAuthenticatedUser() {
            // Arrange
            UUID id = UUID.randomUUID();
            User authUser = new User(
                    id,
                    "user@example.com",
                    "Test User",
                    "TestPassword123"
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(authUser);
            doNothing().when(userRepository).deleteById(id);

            // Act
            underTest.deleteCurrentUser();

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(userRepository).deleteById(id);
        }
    }

}
