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

@DisplayName("RegisterUserRequest")
class RegisterUserRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private RegisterUserRequest buildValidRequest() {
        return new RegisterUserRequest(
                "user@example.com",
                "Test User",
                "TestPassword123"
        );
    }

    @Test
    @DisplayName("Valid request should have no violations")
    void validRequestShouldHaveNoViolations() {
        // Arrange
        RegisterUserRequest request = buildValidRequest();

        // Act
        Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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
            RegisterUserRequest request = buildValidRequest();
            request.setEmail(email);

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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
    @DisplayName("name")
    class NameTests {
        @ParameterizedTest(name = "{index} - \"{0}\" → {1}")
        @MethodSource("provideInvalidNames")
        @DisplayName("Invalid names should fail validation")
        void invalidNamesShouldFailValidation(String name, String expectedMessage) {
            // Arrange
            RegisterUserRequest request = buildValidRequest();
            request.setName(name);

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(expectedMessage));
        }

        static Stream<Arguments> provideInvalidNames() {
            return Stream.of(
                    Arguments.of(null, "Name must be specified."),
                    Arguments.of(" ", "Name must be specified."),
                    Arguments.of("Test123!", "Name must only contain letters, spaces, hyphens, and apostrophes."),
                    Arguments.of("a".repeat(33), "Name must not exceed 32 characters.")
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
            RegisterUserRequest request = buildValidRequest();
            request.setPassword(password);

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(expectedMessage));
        }

        static Stream<Arguments> provideInvalidPasswords() {
            return Stream.of(
                    Arguments.of(null, "Password must be specified."),
                    Arguments.of(" ", "Password must be specified."),
                    Arguments.of("lowercase1", "Password must contain at least one uppercase letter, one lowercase letter, and one number."),
                    Arguments.of("UPPERCASE1", "Password must contain at least one uppercase letter, one lowercase letter, and one number."),
                    Arguments.of("NoDigitsHere", "Password must contain at least one uppercase letter, one lowercase letter, and one number."),
                    Arguments.of("Pass1", "Password must be between 8 and 128 characters."),
                    Arguments.of("Aa1".repeat(43), "Password must be between 8 and 128 characters.") // 129 chars
            );
        }
    }

}
