package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.exception.EmailAlreadyExistsException;
import com.yumatic.backend.domain.exception.InvalidCredentialsException;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.UserRepository;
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

import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService")
public class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoderService passwordEncoderService;

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private TokenGeneratorService tokenGeneratorService;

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
            String email = "test@example.com";
            String name = "Test User";
            String rawPassword = "testPassword123";
            String encodedPassword = "$2a$12$Ohz5SrUV4hOO6Il23xsDKONE19EO90YV220r60vGaMJW5XwRiT49y";
            User inputUser = User.builder()
                    .email(email)
                    .name(name)
                    .password(rawPassword)
                    .build();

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
            verify(userRepository, times(1)).findByEmail(email);
            verify(passwordEncoderService, times(1)).encode(rawPassword);
            verify(userRepository, times(1)).save(inputUser);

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
            User inputUser = User.builder()
                    .email(email)
                    .name("Test User")
                    .password("testPassword123")
                    .build();
            User existingUser = User.builder()
                    .email(email)
                    .name("Existing User")
                    .password("anotherPassword987")
                    .build();

            when(userRepository.findByEmail(email)).thenReturn(Optional.of(existingUser));

            // Act & Assert
            assertThatThrownBy(() ->  underTest.register(inputUser))
                    .isInstanceOf(EmailAlreadyExistsException.class)
                    .hasMessage("Email is already in use: " + email);

            verify(userRepository, times(1)).findByEmail(email);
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
            String email = "test@example.com";
            String password = "testPassword123";
            String expectedToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...";
            User user = User.builder()
                    .email(email)
                    .password(password)
                    .build();

            doNothing().when(authenticationService).authenticate(email, password);
            when(tokenGeneratorService.generateToken(email)).thenReturn(expectedToken);

            // Act
            String result = underTest.login(user);

            // Assert
            verify(authenticationService, times(1)).authenticate(email, password);
            verify(tokenGeneratorService, times(1)).generateToken(email);

            assertThat(result)
                    .isNotNull()
                    .isEqualTo(expectedToken);
        }

        @Test
        @DisplayName("Should throw InvalidCredentialsException when authentication fails")
        void shouldThrowInvalidCredentialsExceptionWhenAuthenticationFails() {
            // Arrange
            String email = "test@example.com";
            String password = "wrongPassword";
            User user = User.builder()
                    .email(email)
                    .password(password)
                    .build();

            doThrow(new InvalidCredentialsException()).when(authenticationService).authenticate(email, password);

            // Act & Assert
            assertThatThrownBy(() -> underTest.login(user))
                    .isInstanceOf(InvalidCredentialsException.class)
                    .hasMessage("Invalid credentials");

            verify(authenticationService, times(1)).authenticate(email, password);
            verify(tokenGeneratorService, never()).generateToken(anyString());
        }
    }

}
