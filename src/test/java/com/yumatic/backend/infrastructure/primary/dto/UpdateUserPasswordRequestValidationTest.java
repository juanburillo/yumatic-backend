package com.yumatic.backend.infrastructure.primary.dto;

import com.yumatic.backend.infrastructure.primary.validation.ValidationSequences;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Set;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("UpdateUserPasswordRequest")
public class UpdateUserPasswordRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }
    
    private UpdateUserPasswordRequest buildValidRequest() {
        return new UpdateUserPasswordRequest(
                "CurrentPassword123",
                "NewPassword123"
        );
    }
    
    @Test
    @DisplayName("Valid request should have no violations")
    void validRequestShouldHaveNoViolations() {
        // Arrange
        UpdateUserPasswordRequest request = buildValidRequest();

        // Act
        Set<ConstraintViolation<UpdateUserPasswordRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

        // Assert
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest(name = "{index} - \"{0}\" → {1}")
    @MethodSource("provideInvalidCurrentPasswords")
    @DisplayName("Invalid current passwords should fail validation")
    void invalidCurrentPasswordsShouldFailValidation(String currentPassword, String expectedMessage) {
        // Arrange
        UpdateUserPasswordRequest request = buildValidRequest();
        request.setCurrentPassword(currentPassword);

        // Act
        Set<ConstraintViolation<UpdateUserPasswordRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

        // Assert
        assertThat(violations)
                .isNotEmpty()
                .anyMatch(v -> v.getMessage().equals(expectedMessage));
    }

    static Stream<Arguments> provideInvalidCurrentPasswords() {
        return Stream.of(
                Arguments.of(null, "Current password must be specified."),
                Arguments.of(" ", "Current password must be specified.")
        );
    }

    @ParameterizedTest(name = "{index} - \"{0}\" → {1}")
    @MethodSource("provideInvalidNewPasswords")
    @DisplayName("Invalid new passwords should fail validation")
    void invalidNewPasswordsShouldFailValidation(String newPassword, String expectedMessage) {
        // Arrange
        UpdateUserPasswordRequest request = buildValidRequest();
        request.setNewPassword(newPassword);

        // Act
        Set<ConstraintViolation<UpdateUserPasswordRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

        // Assert
        assertThat(violations)
                .isNotEmpty()
                .anyMatch(v -> v.getMessage().equals(expectedMessage));
    }

    static Stream<Arguments> provideInvalidNewPasswords() {
        return Stream.of(
                Arguments.of(null, "New password must be specified."),
                Arguments.of(" ", "New password must be specified."),
                Arguments.of("lowercase1", "New password must contain at least one uppercase letter, one lowercase letter, and one number."),
                Arguments.of("UPPERCASE1", "New password must contain at least one uppercase letter, one lowercase letter, and one number."),
                Arguments.of("NoDigitsHere", "New password must contain at least one uppercase letter, one lowercase letter, and one number."),
                Arguments.of("Pass1", "New password must be between 8 and 128 characters."),
                Arguments.of("Aa1".repeat(43), "New password must be between 8 and 128 characters.") // 129 chars.
        );
    }
    
}
