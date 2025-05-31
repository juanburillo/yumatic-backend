package com.yumatic.backend.infrastructure.primary.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("LoginUserRequest")
public class LoginUserRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private LoginUserRequest buildValidRequest() {
        return LoginUserRequest.builder()
                .email("test@example.com")
                .password("testPassword123")
                .build();
    }

    @Test
    @DisplayName("Valid request should have no violations")
    void validRequestShouldHaveNoViolations() {
        // Arrange
        LoginUserRequest request = buildValidRequest();

        // Act
        Set<ConstraintViolation<LoginUserRequest>> violations = validator.validate(request);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Nested
    @DisplayName("email")
    class EmailTests {
        @Test
        @DisplayName("Null email should fail validation")
        void nullEmailShouldFailValidation() {
            // Arrange
            String validationMessage = "Email must be specified";

            LoginUserRequest request = buildValidRequest();
            request.setEmail(null);

            // Act
            Set<ConstraintViolation<LoginUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Blank email should fail validation")
        void blankEmailShouldFailValidation() {
            // Arrange
            String validationMessage = "Email must be specified";

            LoginUserRequest request = buildValidRequest();
            request.setEmail(" ");

            // Act
            Set<ConstraintViolation<LoginUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Invalid email format should fail validation")
        void invalidEmailFormatShouldFailValidation() {
            // Arrange
            String validationMessage = "Must provide a valid email";

            LoginUserRequest request = buildValidRequest();
            request.setEmail("invalid-email");

            // Act
            Set<ConstraintViolation<LoginUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Long email should fail validation")
        void longEmailShouldFailValidation() {
            // Arrange
            String validationMessage = "Email must not exceed 254 characters";

            LoginUserRequest request = buildValidRequest();
            request.setEmail("a".repeat(243) + "@example.com");

            // Act
            Set<ConstraintViolation<LoginUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

    @Nested
    @DisplayName("password")
    class PasswordTests {
        @Test
        @DisplayName("Null password should fail validation")
        void nullPasswordShouldFailValidation() {
            // Arrange
            String validationMessage = "Password must be specified";

            LoginUserRequest request = buildValidRequest();
            request.setPassword(null);

            // Act
            Set<ConstraintViolation<LoginUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Blank password should fail validation")
        void blankPasswordShouldFailValidation() {
            // Arrange
            String validationMessage = "Password must be specified";

            LoginUserRequest request = buildValidRequest();
            request.setPassword(" ");

            // Act
            Set<ConstraintViolation<LoginUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Long password should fail validation")
        void loongPasswordShouldFailValidation() {
            // Arrange
            String validationMessage = "Password must not exceed 128 characters";

            LoginUserRequest request = buildValidRequest();
            request.setPassword("aA1".repeat(43));

            // Act
            Set<ConstraintViolation<LoginUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

}
