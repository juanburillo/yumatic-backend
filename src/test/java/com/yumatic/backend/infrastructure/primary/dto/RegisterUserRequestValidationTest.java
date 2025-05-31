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

@DisplayName("RegisterUserRequest")
public class RegisterUserRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private RegisterUserRequest buildValidRequest() {
        return RegisterUserRequest.builder()
                .email("test@example.com")
                .name("Test User")
                .password("testPassword123")
                .build();
    }

    @Test
    @DisplayName("Valid request should have no violations")
    void validRequestShouldHaveNoViolations() {
        // Arrange
        RegisterUserRequest request = buildValidRequest();

        // Act
        Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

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

            RegisterUserRequest request = buildValidRequest();
            request.setEmail(null);

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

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

            RegisterUserRequest request = buildValidRequest();
            request.setEmail(" ");

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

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

            RegisterUserRequest request = buildValidRequest();
            request.setEmail("invalid-email");

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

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

            RegisterUserRequest request = buildValidRequest();
            request.setEmail("a".repeat(243) + "@example.com");

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

    @Nested
    @DisplayName("name")
    class NameTests {
        @Test
        @DisplayName("Null name should fail validation")
        void nullNameShouldFailValidation() {
            // Arrange
            String validationMessage = "Name must be specified";

            RegisterUserRequest request = buildValidRequest();
            request.setName(null);

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Blank name should fail validation")
        void blankNameShouldFailValidation() {
            // Arrange
            String validationMessage = "Name must be specified";

            RegisterUserRequest request = buildValidRequest();
            request.setName(" ");

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Invalid name should fail validation")
        void invalidNameShouldFailValidation() {
            // Arrange
            String validationMessage = "Name must only contain letters, spaces, hyphens, and apostrophes";

            RegisterUserRequest request = buildValidRequest();
            request.setName("Test123!");

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Long name should fail validation")
        void longNameShouldFailValidation() {
            // Arrange
            String validationMessage = "Name must not exceed 32 characters";

            RegisterUserRequest request = buildValidRequest();
            request.setName("a".repeat(33));

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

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

            RegisterUserRequest request = buildValidRequest();
            request.setPassword(null);

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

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

            RegisterUserRequest request = buildValidRequest();
            request.setPassword(" ");

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Password without uppercase should fail validation")
        void passwordWithoutUppercaseShouldFailValidation() {
            // Arrange
            String validationMessage = "Password must contain at least one uppercase letter, one lowercase letter, and one number";

            RegisterUserRequest request = buildValidRequest();
            request.setPassword("lowercase1");

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Password without lowercase should fail validation")
        void passwordWithoutLowercaseShouldFailValidation() {
            // Arrange
            String validationMessage = "Password must contain at least one uppercase letter, one lowercase letter, and one number";

            RegisterUserRequest request = buildValidRequest();
            request.setPassword("UPPERCASE1");

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Password without digit should fail validation")
        void passwordWithoutDigitShouldFailValidation() {
            // Arrange
            String validationMessage = "Password must contain at least one uppercase letter, one lowercase letter, and one number";

            RegisterUserRequest request = buildValidRequest();
            request.setPassword("NoDigitsHere");

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Short password should fail validation")
        void shortPasswordShouldFailValidation() {
            // Arrange
            String validationMessage = "Password must be between 8 and 128 characters";

            RegisterUserRequest request = buildValidRequest();
            request.setPassword("Pass1");

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Long password should fail validation")
        void loongPasswordShouldFailValidation() {
            // Arrange
            String validationMessage = "Password must be between 8 and 128 characters";

            RegisterUserRequest request = buildValidRequest();
            request.setPassword("aA1".repeat(43));

            // Act
            Set<ConstraintViolation<RegisterUserRequest>> violations = validator.validate(request);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

}
