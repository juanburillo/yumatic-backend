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

@DisplayName("DeleteUserRequest")
public class DeleteUserRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private DeleteUserRequest buildValidRequest() {
        return new DeleteUserRequest("TestPassword123");
    }

    @Test
    @DisplayName("Valid request should have no violations.")
    void validRequestShouldHaveNoViolations() {
        // Arrange
        DeleteUserRequest request = buildValidRequest();

        // Act
        Set<ConstraintViolation<DeleteUserRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

        // Assert
        assertThat(violations).isEmpty();
    }

    @ParameterizedTest(name = "{index} - \"{0}\" → {1}")
    @MethodSource("provideInvalidPasswords")
    @DisplayName("Invalid passwords should fail validation")
    void invalidPasswordsShouldFailValidation(String password, String expectedMessage) {
        // Arrange
        DeleteUserRequest request = buildValidRequest();
        request.setPassword(password);

        // Act
        Set<ConstraintViolation<DeleteUserRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

        // Assert
        assertThat(violations)
                .isNotEmpty()
                .anyMatch(v -> v.getMessage().equals(expectedMessage));
    }

    static Stream<Arguments> provideInvalidPasswords() {
        return Stream.of(
                Arguments.of(null, "Password must be specified."),
                Arguments.of(" ", "Password must be specified.")
        );
    }

}
