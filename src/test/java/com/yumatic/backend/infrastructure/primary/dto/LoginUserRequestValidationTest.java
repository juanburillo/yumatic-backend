package com.yumatic.backend.infrastructure.primary.dto;

import com.yumatic.backend.infrastructure.primary.validation.ValidationSequences;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("LoginUserRequest")
class LoginUserRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private LoginUserRequest buildValidRequest() {
        return new LoginUserRequest(
                "user@example.com",
                "TestPassword123"
        );
    }

    @Test
    @DisplayName("Valid request should have no violations")
    void validRequestShouldHaveNoViolations() {
        // Arrange
        LoginUserRequest request = buildValidRequest();

        // Act
        Set<ConstraintViolation<LoginUserRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Nested
    @DisplayName("email")
    class EmailTests {
        @ParameterizedTest(name = "{index} - \"{0}\" → {1}")
        @MethodSource("provideInvalidEmails")
        @DisplayName("Invalid emails should fail validation")
        void invalidEmailsShouldFailValidation(String email, String expectedMessage) {
            // Arrange
            LoginUserRequest request = buildValidRequest();
            request.setEmail(email);

            // Act
            Set<ConstraintViolation<LoginUserRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(expectedMessage));
        }

        static Stream<Arguments> provideInvalidEmails() {
            return Stream.of(
                    Arguments.of(null, "Email must be specified."),
                    Arguments.of(" ", "Email must be specified."),
                    Arguments.of("invalid-email", "Must provide a valid email."),
                    Arguments.of("a".repeat(243) + "@example.com", "Email must not exceed 254 characters.")
            );
        }
    }

    @Nested
    @DisplayName("password")
    class PasswordTests {
        @ParameterizedTest(name = "{index} - \"{0}\" → {1}")
        @MethodSource("provideInvalidPasswords")
        @DisplayName("Invalid passwords should fail validation")
        void invalidPasswordsShouldFailValidation(String password, String expectedMessage) {
            // Arrange
            LoginUserRequest request = buildValidRequest();
            request.setPassword(password);

            // Act
            Set<ConstraintViolation<LoginUserRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(expectedMessage));
        }

        static Stream<Arguments> provideInvalidPasswords() {
            return Stream.of(
                    Arguments.of(null, "Password must be specified."),
                    Arguments.of(" ", "Password must be specified."),
                    Arguments.of("aA1".repeat(43), "Password must not exceed 128 characters.")
            );
        }
    }

}
