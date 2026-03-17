package com.yumatic.backend.infrastructure.primary.dto;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.infrastructure.primary.validation.ValidationSequences;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("GenerateRecipeRequest")
class GenerateRecipeRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private GenerateRecipeRequest buildValidRequest() {
        return new GenerateRecipeRequest(
                List.of("Steak", "Rice"),
                String.valueOf(MealType.LUNCH),
                List.of(String.valueOf(DietType.OMNIVORE)),
                1000
        );
    }

    @Test
    @DisplayName("Valid request should have no violations")
    void validRequestShouldHaveNoViolations() {
        // Arrange
        GenerateRecipeRequest request = buildValidRequest();

        // Act
        Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Nested
    @DisplayName("ingredients")
    class IngredientsTests {
        @Test
        @DisplayName("Null ingredients should fail validation")
        void nullIngredientsShouldFailValidation() {
            // Arrange
            String validationMessage = "Ingredients must be specified.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setIngredients(null);

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Empty ingredients should fail validation")
        void emptyIngredientsShouldFailValidation() {
            // Arrange
            String validationMessage = "Ingredients must be specified.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setIngredients(List.of());

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Blank ingredient should fail validation")
        void blankIngredientShouldFailValidation() {
            // Arrange
            String validationMessage = "Every ingredient must be specified.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setIngredients(List.of("Steak", " "));

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Long ingredient should fail validation")
        void longIngredientShouldFailValidation() {
            // Arrange
            String validationMessage = "Every ingredient must not exceed 255 characters.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setIngredients(List.of("Steak", "a".repeat(256)));

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

    @Nested
    @DisplayName("mealType")
    class MealTypeTests {
        @Test
        @DisplayName("Null meal type should fail validation")
        void nullMealTypeShouldFailValidation() {
            // Arrange
            String validationMessage = "Meal type must be specified.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setMealType(null);

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Blank meal type should fail validation")
        void blankMealTypeShouldFailValidation() {
            // Arrange
            String validationMessage = "Meal type must be specified.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setMealType(" ");

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Long meal type should fail validation")
        void longMealTypeShouldFailValidation() {
            // Arrange
            String validationMessage = "Meal type must not exceed 32 characters.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setMealType("a".repeat(33));

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

    @Nested
    @DisplayName("dietTypes")
    class DietTypeTests {
        @Test
        @DisplayName("Null diet types should fail validation")
        void nullDietTypesShouldFailValidation() {
            // Arrange
            String validationMessage = "Diet types must be specified.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setDietTypes(null);

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Empty diet types should fail validation")
        void emptyDietTypesShouldFailValidation() {
            // Arrange
            String validationMessage = "Diet types must be specified.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setDietTypes(List.of());

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Blank diet type item should fail validation")
        void blankDietTypeItemShouldFailValidation() {
            // Arrange
            String validationMessage = "Every diet type must be specified.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setDietTypes(List.of(" "));

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Long diet type item should fail validation")
        void longDietTypeItemShouldFailValidation() {
            // Arrange
            String validationMessage = "Diet types must not exceed 32 characters.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setDietTypes(List.of("a".repeat(33)));

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

    @Nested
    @DisplayName("calories")
    class CaloriesTests {
        @Test
        @DisplayName("Null calories should fail validation")
        void nullCaloriesShouldFailValidation() {
            // Arrange
            String validationMessage = "Calories must be specified.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setCalories(null);

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Low calories should fail validation")
        void lowCaloriesShouldFailValidation() {
            // Arrange
            String validationMessage = "Calories must be at least 1.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setCalories(0);

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("High calories should fail validation")
        void highCaloriesShouldFailValidation() {
            // Arrange
            String validationMessage = "Calories must be at most 3500.";

            GenerateRecipeRequest request = buildValidRequest();
            request.setCalories(5000);

            // Act
            Set<ConstraintViolation<GenerateRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

}
