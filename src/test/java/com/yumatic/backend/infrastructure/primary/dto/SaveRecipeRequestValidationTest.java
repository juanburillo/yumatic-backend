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

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("SaveRecipeRequest")
class SaveRecipeRequestValidationTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    private SaveRecipeRequest buildValidRequest() {
        return new SaveRecipeRequest(
                "Grilled Steak & Rice",
                "A healthy, high-protein meal.",
                "LUNCH",
                List.of("OMNIVORE"),
                500,
                List.of("Steak", "Rice"),
                "Step 1\nStep 2",
                "Serve hot."
        );
    }

    @Test
    @DisplayName("Valid request should have no violations")
    void validRequestShouldHaveNoViolations() {
        // Arrange
        SaveRecipeRequest request = buildValidRequest();

        // Act
        Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

        // Assert
        assertThat(violations).isEmpty();
    }

    @Nested
    @DisplayName("title")
    class TitleTests {
        @Test
        @DisplayName("Null title should fail validation")
        void nullTitleShouldFailValidation() {
            // Arrange
            String validationMessage = "Title must be specified.";

            SaveRecipeRequest request = buildValidRequest();
            request.setTitle(null);

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Blank title should fail validation")
        void blankTitleShouldFailValidation() {
            // Arrange
            String validationMessage = "Title must be specified.";

            SaveRecipeRequest request = buildValidRequest();
            request.setTitle(" ");

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Long title should fail validation")
        void longTitleShouldFailValidation() {
            // Arrange
            String validationMessage = "Title must not exceed 255 characters.";

            SaveRecipeRequest request = buildValidRequest();
            request.setTitle("a".repeat(256));

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

    @Nested
    @DisplayName("description")
    class DescriptionTests {
        @Test
        @DisplayName("Null description should fail validation")
        void nullDescriptionShouldFailValidation() {
            // Arrange
            String validationMessage = "Description must be specified.";

            SaveRecipeRequest request = buildValidRequest();
            request.setDescription(null);

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Blank description should fail validation")
        void blankDescriptionShouldFailValidation() {
            // Arrange
            String validationMessage = "Description must be specified.";

            SaveRecipeRequest request = buildValidRequest();
            request.setDescription(" ");

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Long description should fail validation")
        void longDescriptionShouldFailValidation() {
            // Arrange
            String validationMessage = "Description must not exceed 255 characters.";

            SaveRecipeRequest request = buildValidRequest();
            request.setDescription("a".repeat(256));

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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

            SaveRecipeRequest request = buildValidRequest();
            request.setMealType(null);

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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

            SaveRecipeRequest request = buildValidRequest();
            request.setMealType(" ");

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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

            SaveRecipeRequest request = buildValidRequest();
            request.setMealType("a".repeat(33));

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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
            String validationMessage = "Diet types must be specified";

            SaveRecipeRequest request = buildValidRequest();
            request.setDietTypes(null);

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Empty diet types should fail validation")
        void emptyDietTypesShouldFailValidation() {
            // Arrange
            String validationMessage = "Diet types must be specified";

            SaveRecipeRequest request = buildValidRequest();
            request.setDietTypes(List.of());

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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

            SaveRecipeRequest request = buildValidRequest();
            request.setDietTypes(List.of(" "));

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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

            SaveRecipeRequest request = buildValidRequest();
            request.setDietTypes(List.of("a".repeat(33)));

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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

            SaveRecipeRequest request = buildValidRequest();
            request.setCalories(null);

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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

            SaveRecipeRequest request = buildValidRequest();
            request.setCalories(0);

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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

            SaveRecipeRequest request = buildValidRequest();
            request.setCalories(5000);

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

    @Nested
    @DisplayName("ingredients")
    class IngredientsTests {
        @Test
        @DisplayName("Null ingredients should fail validation")
        void nullIngredientsShouldFailValidation() {
            // Arrange
            String validationMessage = "Ingredients must be specified.";

            SaveRecipeRequest request = buildValidRequest();
            request.setIngredients(null);

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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

            SaveRecipeRequest request = buildValidRequest();
            request.setIngredients(List.of());

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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

            SaveRecipeRequest request = buildValidRequest();
            request.setIngredients(List.of("Steak", " "));

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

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

            SaveRecipeRequest request = buildValidRequest();
            request.setIngredients(List.of("Steak", "a".repeat(256)));

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

    @Nested
    @DisplayName("preparationGuide")
    class PreparationGuideTests {
        @Test
        @DisplayName("Null preparation guide should fail validation")
        void nullPreparationGuideShouldFailValidation() {
            // Arrange
            String validationMessage = "Preparation guide must be specified.";

            SaveRecipeRequest request = buildValidRequest();
            request.setPreparationGuide(null);

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }

        @Test
        @DisplayName("Blank preparation guide should fail validation")
        void blankPreparationGuideShouldFailValidation() {
            // Arrange
            String validationMessage = "Preparation guide must be specified.";

            SaveRecipeRequest request = buildValidRequest();
            request.setPreparationGuide(" ");

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

    @Nested
    @DisplayName("finalTips")
    class FinalTipsTests {
        @Test
        @DisplayName("Long final tips should fail validation")
        void longFinalTipsShouldFailValidation() {
            // Arrange
            String validationMessage = "Final tips must not exceed 255 characters.";

            SaveRecipeRequest request = buildValidRequest();
            request.setFinalTips("a".repeat(256));

            // Act
            Set<ConstraintViolation<SaveRecipeRequest>> violations = validator.validate(request, ValidationSequences.Complete.class);

            // Assert
            assertThat(violations)
                    .isNotEmpty()
                    .anyMatch(v -> v.getMessage().equals(validationMessage));
        }
    }

}
