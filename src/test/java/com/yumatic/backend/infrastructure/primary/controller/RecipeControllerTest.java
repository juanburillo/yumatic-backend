package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.RecipeService;
import com.yumatic.backend.infrastructure.primary.dto.*;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

import static com.yumatic.backend.infrastructure.mapper.RecipeMapper.toDomain;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.InstanceOfAssertFactories.LIST;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecipeController")
class RecipeControllerTest {

    @Mock
    private RecipeService recipeService;

    @InjectMocks
    private RecipeController underTest;

    @Nested
    @DisplayName("generate()")
    class GenerateTests {
        @Test
        @DisplayName("Should generate recipe correctly")
        void shouldGenerateRecipeCorrectly() {
            // Arrange
            GenerateRecipeRequest request = new GenerateRecipeRequest(
                    List.of("Steak", "Rice"),
                    "LUNCH",
                    "OMNIVORE",
                    600
            );

            GenerateRecipeResponse response = new GenerateRecipeResponse(
                    "Grilled Steak & Rice",
                    "A healthy, high-protein meal.",
                    MealType.LUNCH,
                    DietType.OMNIVORE,
                    600,
                    List.of("Steak", "Rice"),
                    "Step 1\nStep 2",
                    "Serve hot."
            );

            when(recipeService.generate(toDomain(request), Language.ENGLISH)).thenReturn(toDomain(response));

            // Act
            GenerateRecipeResponse result = underTest.generate(request, String.valueOf(Language.ENGLISH));

            // Assert
            verify(recipeService).generate(toDomain(request),Language.ENGLISH);

            assertThat(result)
                    .isNotNull()
                    .extracting(GenerateRecipeResponse::getTitle, GenerateRecipeResponse::getCalories)
                    .containsExactly("Grilled Steak & Rice", 600);
        }

        @Test
        @DisplayName("Should fail recipe generation when meal type is not valid")
        void shouldFailRecipeGenerationWhenMealTypeIsNotValid() {
            // Arrange
            String invalidMealType = "INVALID_MEAL_TYPE";

            GenerateRecipeRequest request = new GenerateRecipeRequest(
                    List.of("Steak", "Rice"),
                    invalidMealType,
                    "OMNIVORE",
                    600
            );

            // Act & Assert
            assertThatThrownBy(() -> underTest.generate(request, String.valueOf(Language.ENGLISH)))
                    .isInstanceOf(ResponseStatusException.class)
                    .hasMessage("400 BAD_REQUEST \"Invalid meal type: " + invalidMealType + "\"");
        }

        @Test
        @DisplayName("Should fail recipe generation when diet type is not valid")
        void shouldFailRecipeGenerationWhenDietTypeIsNotValid() {
            // Arrange
            String invalidDietType = "INVALID_DIET_TYPE";

            GenerateRecipeRequest request = new GenerateRecipeRequest(
                    List.of("Steak", "Rice"),
                    "LUNCH",
                    invalidDietType,
                    600
            );

            // Act & Assert
            assertThatThrownBy(() -> underTest.generate(request, String.valueOf(Language.ENGLISH)))
                    .isInstanceOf(ResponseStatusException.class)
                    .hasMessage("400 BAD_REQUEST \"Invalid diet type: " + invalidDietType + "\"");
        }
    }

    @Nested
    @DisplayName("findRecipes()")
    class FindRecipesTests {
        @Test
        @DisplayName("Should return recipe by ID")
        void shouldReturnRecipeById() {
            UUID id = UUID.randomUUID();
            Recipe recipe = new Recipe(
                    id,
                    new User(UUID.randomUUID(),"test@example.com", "Test User", "TestPassword123", (byte) 3, null),
                    "Recipe",
                    "Description",
                    MealType.LUNCH,
                    DietType.OMNIVORE,
                    500,
                    List.of(new Ingredient(1L, "Ingredient", IngredientCategory.MEATS)),
                    "Preparation Guide",
                    "Final Tips"
            );

            when(recipeService.findById(id)).thenReturn(recipe);

            // Act
            Object result = underTest.findRecipes(id, null);

            // Assert
            verify(recipeService).findById(id);

            assertThat(result)
                    .isInstanceOf(GetRecipeResponse.class)
                    .extracting("id", "mealType", "dietType")
                    .containsExactly(id, MealType.LUNCH, DietType.OMNIVORE);
        }

        @Test
        @DisplayName("Should return recipes by user ID")
        void shouldReturnRecipesByUserId() {
            UUID userId = UUID.randomUUID();
            List<Recipe> recipes = List.of(
                    new Recipe(
                            UUID.randomUUID(),
                            new User(userId, "test@example.com", "Test User", "TestPassword123", (byte) 3, null),
                            "Recipe",
                            "Description",
                            MealType.LUNCH,
                            DietType.OMNIVORE,
                            500,
                            List.of(new Ingredient(1L, "Ingredient", IngredientCategory.MEATS)),
                            "Preparation Guide",
                            "Final Tips"
                    )
            );

            when(recipeService.findByUserId(userId)).thenReturn(recipes);

            // Act
            Object result = underTest.findRecipes(null, userId);

            // Assert
            verify(recipeService).findByUserId(userId);

            assertThat(result)
                    .asInstanceOf(LIST)
                    .hasSize(1)
                    .allSatisfy(recipe -> {
                        assertThat(recipe).isInstanceOf(GetRecipeResponse.class);
                    });
        }

        @Test
        @DisplayName("Should throw exception when no params are provided")
        void shouldThrowExceptionWhenNoParamsAreProvided() {
            assertThatThrownBy(() -> underTest.findRecipes(null, null))
                    .isInstanceOf(ResponseStatusException.class)
                    .hasMessage("400 BAD_REQUEST \"A parameter must be specified\"");
        }
    }

    @Nested
    @DisplayName("save()")
    class SaveTests {
        @Test
        @DisplayName("Should save recipe")
        void shouldSaveRecipe() {
            SaveRecipeRequest request = new SaveRecipeRequest(
                    "Recipe", "Description", "LUNCH", "OMNIVORE", 500,
                    List.of("Ingredient"), "Preparation Guide", "Final Tips"
            );

            Recipe recipe = new Recipe(
                    UUID.randomUUID(),
                    new User(UUID.randomUUID(), "test@example.com", "Test User", "TestPassword123", (byte) 3, null),
                    "Recipe",
                    "Description",
                    MealType.LUNCH,
                    DietType.OMNIVORE,
                    500,
                    List.of(new Ingredient(1L, "Ingredient", IngredientCategory.MEATS)),
                    "Preparation Guide",
                    "Final Tips"
            );

            when(recipeService.save(any())).thenReturn(recipe);

            // Act
            SaveRecipeResponse result = underTest.save(request);

            // Assert
            verify(recipeService).save(any());

            assertThat(result)
                    .isNotNull()
                    .extracting(SaveRecipeResponse::getTitle, SaveRecipeResponse::getCalories)
                    .containsExactly("Recipe", 500);
        }
    }

    @Nested
    @DisplayName("deleteById()")
    class DeleteByIdTests {
        @Test
        @DisplayName("Should delete recipe by ID")
        void shouldDeleteRecipeById() {
            // Arrange
            UUID id = UUID.randomUUID();

            // Act
            underTest.deleteById(id);

            // Assert
            verify(recipeService).deleteById(id);
        }
    }

}
