package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.exception.NoGenerationTokensLeftException;
import com.yumatic.backend.domain.exception.RecipeNotFoundException;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.IngredientRepository;
import com.yumatic.backend.domain.repository.RecipeRepository;
import com.yumatic.backend.domain.service.AuthenticatedUserProvider;
import com.yumatic.backend.domain.service.GenerationClient;
import com.yumatic.backend.domain.service.UserService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecipeServiceImpl")
public class RecipeServiceImplTest {

    @Mock
    private RecipeRepository recipeRepository;

    @Mock
    private GenerationClient generationClient;

    @Mock
    private UserService userService;

    @Mock
    private IngredientRepository ingredientRepository;

    @Mock
    private AuthenticatedUserProvider authUserProvider;

    @InjectMocks
    private RecipeServiceImpl underTest;

    @Nested
    @DisplayName("generate()")
    class GenerateTests {
        @Test
        @DisplayName("Should return generated recipe if user has enough tokens")
        void shouldReturnGeneratedRecipeIfUserHasEnoughTokens() {
            // Arrange
            Recipe recipeRequest = new Recipe(
                    null,
                    null,
                    null,
                    null,
                    MealType.LUNCH,
                    DietType.OMNIVORE,
                    500,
                    List.of(new Ingredient(1L, "Steak", IngredientCategory.MEATS)),
                    null,
                    null
            );

            Recipe recipeResponse = new Recipe(
                    null,
                    null,
                    "Steak",
                    "Description",
                    MealType.LUNCH,
                    DietType.OMNIVORE,
                    500,
                    List.of(new Ingredient(1L, "Steak", IngredientCategory.MEATS)),
                    "Preparation",
                    "Serve Hot"
            );

            when(userService.hasGenerationTokens()).thenReturn(true);
            when(generationClient.generateRecipe(recipeRequest, Language.ENGLISH)).thenReturn(recipeResponse);

            // Act
            Recipe result = underTest.generate(recipeRequest, Language.ENGLISH);

            // Assert
            verify(userService).hasGenerationTokens();
            verify(generationClient).generateRecipe(recipeRequest, Language.ENGLISH);

            assertThat(result).isEqualTo(recipeResponse);
        }

        @Test
        @DisplayName("Should throw NoGenerationTokensLeftException when user has not enough tokens")
        void shouldThrowNoGenerationTokensLeftExceptionWhenUserHasNotEnoughTokens() {
            // Arrange
            when(userService.hasGenerationTokens()).thenReturn(false);

            // Act & Assert
            assertThatThrownBy(() -> underTest.generate(new Recipe(), Language.ENGLISH))
                    .isInstanceOf(NoGenerationTokensLeftException.class)
                    .hasMessage("You used all your generation tokens for today. Try again tomorrow.");
        }
    }

    @Nested
    @DisplayName("findById()")
    class FindByIdTests {
        @Test
        @DisplayName("Should return recipe when recipe with given ID exists")
        void shouldReturnRecipeWhenRecipeWithGivenIdExists() {
            // Arrange
            UUID id = UUID.randomUUID();
            User user = new User(
                    UUID.randomUUID(),
                    "user@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null
            );
            List<Ingredient> ingredients = List.of(
                    new Ingredient(1L, "Steak", IngredientCategory.MEATS),
                    new Ingredient(2L, "Rice", IngredientCategory.GRAINS)
            );

            Recipe expectedRecipe = new Recipe(
                    id,
                    user,
                    "Grilled Steak & Rice",
                    "A healthy, high-protein meal.",
                    MealType.LUNCH,
                    DietType.OMNIVORE,
                    500,
                    ingredients,
                    "Step 1... Step 2...",
                    "Serve hot."
            );

            when(recipeRepository.findById(id)).thenReturn(Optional.of(expectedRecipe));

            // Act
            Recipe result = underTest.findById(id);

            // Assert
            verify(recipeRepository).findById(id);

            assertThat(result)
                    .isNotNull()
                    .satisfies(recipe -> {
                        assertThat(recipe.getId()).isEqualTo(id);
                        assertThat(recipe.getUser()).isEqualTo(user);
                        assertThat(recipe.getMealType()).isEqualTo(MealType.LUNCH);
                        assertThat(recipe.getDietType()).isEqualTo(DietType.OMNIVORE);
                        assertThat(recipe.getIngredients()).isEqualTo(ingredients);
                    });
        }

        @Test
        @DisplayName("Should throw RecipeNotFoundException when recipe does not exist")
        void shouldThrowRecipeNotFoundExceptionWhenRecipeDoesNotExist() {
            // Arrange
            UUID nonExistentId = UUID.randomUUID();

            when(recipeRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> underTest.findById(nonExistentId))
                    .isInstanceOf(RecipeNotFoundException.class)
                    .hasMessage("Recipe not found: " + nonExistentId);

            verify(recipeRepository).findById(nonExistentId);
        }
    }

    @Nested
    @DisplayName("findByUserId()")
    class FindByUserIdTests {
        @Test
        @DisplayName("Should return list of recipes for given user ID")
        void shouldReturnListOfRecipesForGivenUserId() {
            // Arrange
            UUID userId = UUID.randomUUID();
            User user = new User(userId, "user@example.com", "Test User", "TestPassword123", (byte) 3, null);

            List<Recipe> recipes = List.of(
                    new Recipe(
                            UUID.randomUUID(),
                            user,
                            "Recipe 1",
                            "Description 1",
                            MealType.LUNCH,
                            DietType.OMNIVORE,
                            500,
                            List.of(new Ingredient(1L, "Ingredient 1", IngredientCategory.MEATS)),
                            "Preparation Guide",
                            "Final Tips"
                    ),
                    new Recipe(
                            UUID.randomUUID(),
                            user,
                            "Recipe 2",
                            "Description 2",
                            MealType.DINNER,
                            DietType.VEGAN,
                            500,
                            List.of(new Ingredient(2L, "Ingredient 2", IngredientCategory.GRAINS)),
                            "Preparation Guide",
                            "Final Tips"
                    )
            );

            when(recipeRepository.findByUserId(userId)).thenReturn(recipes);

            // Act
            List<Recipe> result = underTest.findByUserId(userId);

            // Assert
            verify(recipeRepository).findByUserId(userId);

            assertThat(result)
                    .hasSize(2)
                    .isEqualTo(recipes);
        }

        @Test
        @DisplayName("Should return empty list when user does not have any recipes")
        void shouldReturnEmptyListWhenUserDoesNotHaveAnyRecipes() {
            // Arrange
            UUID userId = UUID.randomUUID();

            when(recipeRepository.findByUserId(userId)).thenReturn(List.of());

            // Act
            List<Recipe> result = underTest.findByUserId(userId);

            // Assert
            verify(recipeRepository).findByUserId(userId);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("save()")
    class SaveTests {
        @Test
        @DisplayName("Should save recipe with authenticated user")
        void shouldSaveRecipeWithAuthenticatedUser() {
            // Arrange
            UUID id = UUID.randomUUID();

            User user = new User(
                    UUID.randomUUID(),
                    "test@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null
            );

            List<Ingredient> inputIngredients = List.of(
                    new Ingredient(null, "Ingredient 1", null)
            );
            List<Ingredient> persistedIngredients = List.of(
                    new Ingredient(1L, "Ingredient 1", IngredientCategory.MEATS)
            );

            Recipe recipeToSave = new Recipe(
                    null, null, "Recipe", "Description", MealType.LUNCH, DietType.OMNIVORE,
                    500, inputIngredients, "Preparation Guide", "Final Tips"
            );

            Recipe expectedRecipe = new Recipe(
                    id, user, "Recipe", "Description", MealType.LUNCH, DietType.OMNIVORE,
                    500, persistedIngredients, "Preparation Guide", "Final Tips"
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(ingredientRepository.findByName("Ingredient 1")).thenReturn(Optional.of(persistedIngredients.get(0)));
            when(recipeRepository.save(recipeToSave)).thenReturn(expectedRecipe);

            // Act
            Recipe result = underTest.save(recipeToSave);

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(ingredientRepository).findByName("Ingredient 1");
            verify(recipeRepository).save(recipeToSave);

            assertThat(result)
                    .extracting(Recipe::getId, Recipe::getUser, Recipe::getIngredients)
                    .containsExactly(id, user, persistedIngredients);
        }
    }

    @Nested
    @DisplayName("deleteById()")
    class DeleteByIdTests {
        @Test
        @DisplayName("Should delete recipe when it exists")
        void shouldDeleteRecipeWhenItExists() {
            // Arrange
            UUID id = UUID.randomUUID();

            Recipe recipe = new Recipe(
                    id,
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

            when(recipeRepository.findById(id)).thenReturn(Optional.of(recipe));
            doNothing().when(recipeRepository).deleteById(id);

            // Act
            underTest.deleteById(id);

            // Assert
            verify(recipeRepository).findById(id);
            verify(recipeRepository).deleteById(id);
        }

        @Test
        @DisplayName("Should throw RecipeNotFoundException when deleting non-existent recipe")
        void shouldThrowRecipeNotFoundExceptionWhenDeletingNonExistentRecipe() {
            // Arrange
            UUID id = UUID.randomUUID();

            when(recipeRepository.findById(id)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> underTest.deleteById(id))
                    .isInstanceOf(RecipeNotFoundException.class)
                    .hasMessage("Recipe not found: " + id);

            verify(recipeRepository).findById(id);
        }
    }

}
