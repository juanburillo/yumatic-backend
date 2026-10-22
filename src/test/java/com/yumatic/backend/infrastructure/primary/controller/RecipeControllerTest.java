package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.model.GeneratedRecipe;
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
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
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
                    List.of("OMNIVORE"),
                    600
            );

            GenerateRecipeResponse response = new GenerateRecipeResponse(
                    "Grilled Steak & Rice",
                    "A healthy, high-protein meal.",
                    MealType.LUNCH,
                    List.of(DietType.OMNIVORE),
                    600,
                    List.of("200g Steak, seasoned", "1 cup White Rice, cooked"),
                    "Step 1\nStep 2",
                    "Serve hot."
            );

            when(recipeService.generate(toDomain(request), Language.ENGLISH))
                    .thenReturn(new GeneratedRecipe(toDomain(response), "signature"));

            // Act
            GenerateRecipeResponse result = underTest.generate(request, String.valueOf(Language.ENGLISH));

            // Assert
            verify(recipeService).generate(toDomain(request), Language.ENGLISH);

            assertThat(result)
                    .isNotNull()
                    .extracting(GenerateRecipeResponse::getTitle, GenerateRecipeResponse::getCalories,
                            GenerateRecipeResponse::getSignature)
                    .containsExactly("Grilled Steak & Rice", 600, "signature");
        }

        @Test
        @DisplayName("Should fail recipe generation when meal type is not valid")
        void shouldFailRecipeGenerationWhenMealTypeIsNotValid() {
            // Arrange
            String invalidMealType = "INVALID_MEAL_TYPE";

            GenerateRecipeRequest request = new GenerateRecipeRequest(
                    List.of("Steak", "Rice"),
                    invalidMealType,
                    List.of("OMNIVORE"),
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
                    List.of(invalidDietType),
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
                    new User(UUID.randomUUID(), "test@example.com", "Test User", "TestPassword123", (byte) 3, null, false, null, null, null),
                    "Recipe", "Description",
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    List.of("200g Chicken Breast, grilled"),
                    "Preparation Guide", "Final Tips"
            );

            when(recipeService.findById(id)).thenReturn(recipe);

            // Act
            Object result = underTest.findRecipes(id);

            // Assert
            verify(recipeService).findById(id);

            assertThat(result)
                    .isInstanceOf(GetRecipeResponse.class)
                    .extracting("id", "mealType", "dietTypes")
                    .containsExactly(id, MealType.LUNCH, List.of(DietType.OMNIVORE));
        }

        @Test
        @DisplayName("Should return recipes for authenticated user")
        void shouldReturnRecipesForAuthenticatedUser() {
            UUID userId = UUID.randomUUID();
            List<Recipe> recipes = List.of(
                    new Recipe(
                            UUID.randomUUID(),
                            new User(userId, "test@example.com", "Test User", "TestPassword123", (byte) 3, null, false, null, null, null),
                            "Recipe", "Description",
                            MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                            List.of("200g Chicken Breast, grilled"),
                            "Preparation Guide", "Final Tips"
                    )
            );

            when(recipeService.findAll()).thenReturn(recipes);

            // Act
            Object result = underTest.findRecipes(null);

            // Assert
            verify(recipeService).findAll();

            assertThat(result)
                    .asInstanceOf(LIST)
                    .hasSize(1)
                    .allSatisfy(recipe -> {
                        assertThat(recipe).isInstanceOf(GetRecipeResponse.class);
                    });
        }
    }

    @Nested
    @DisplayName("save()")
    class SaveTests {
        @Test
        @DisplayName("Should save recipe")
        void shouldSaveRecipe() {
            SaveRecipeRequest request = new SaveRecipeRequest(
                    "Recipe", "Description", "LUNCH", List.of("OMNIVORE"), 500,
                    List.of("200g Ground Beef, browned"), "Preparation Guide", "Final Tips"
            );

            Recipe recipe = new Recipe(
                    UUID.randomUUID(),
                    new User(UUID.randomUUID(), "test@example.com", "Test User", "TestPassword123", (byte) 3, null, false, null, null, null),
                    "Recipe", "Description",
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    List.of("200g Ground Beef, browned"),
                    "Preparation Guide", "Final Tips"
            );

            when(recipeService.save(any(), any())).thenReturn(recipe);

            // Act
            SaveRecipeResponse result = underTest.save(request);

            // Assert
            verify(recipeService).save(any(), any());

            assertThat(result)
                    .isNotNull()
                    .extracting(SaveRecipeResponse::getTitle, SaveRecipeResponse::getCalories)
                    .containsExactly("Recipe", 500);
        }

        @Test
        @DisplayName("Should pass the generation signature and language to the service")
        void shouldPassSignatureAndLanguage() {
            SaveRecipeRequest request = new SaveRecipeRequest(
                    "Recipe", "Description", "LUNCH", List.of("OMNIVORE"), 500,
                    List.of("200g Ground Beef, browned"), "Preparation Guide", "Final Tips",
                    2, 10, 20, Language.SPANISH, "signature"
            );
            Recipe saved = toDomain(request);
            saved.setUser(new User(UUID.randomUUID(), "test@example.com", "Test User", "TestPassword123", (byte) 3, null, false, null, null, null));

            when(recipeService.save(any(), eq("signature"))).thenReturn(saved);

            // Act
            underTest.save(request);

            // Assert
            verify(recipeService).save(
                    argThat(recipe -> recipe.getLanguage() == Language.SPANISH
                            && recipe.getServings() == 2 && recipe.getCookMinutes() == 20),
                    eq("signature"));
        }
    }

    @Nested
    @DisplayName("share() / unshare()")
    class ShareTests {
        @Test
        @DisplayName("Should return the share id")
        void shouldReturnShareId() {
            UUID id = UUID.randomUUID();
            Recipe recipe = new Recipe();
            recipe.setShareId("abc123def4");
            when(recipeService.share(id)).thenReturn(recipe);

            ShareRecipeResponse result = underTest.share(id);

            assertThat(result.getShareId()).isEqualTo("abc123def4");
        }

        @Test
        @DisplayName("Should unshare the recipe")
        void shouldUnshareRecipe() {
            UUID id = UUID.randomUUID();

            underTest.unshare(id);

            verify(recipeService).unshare(id);
        }
    }

    @Nested
    @DisplayName("count()")
    class CountByUserIdTests {
        @Test
        @DisplayName("Should return recipe count for the given user ID")
        void shouldReturnRecipeCountForUserId() {
            // Arrange
            UUID userId = UUID.randomUUID();

            when(recipeService.count()).thenReturn(5);

            // Act
            int result = underTest.count();

            // Assert
            verify(recipeService).count();

            assertThat(result).isEqualTo(5);
        }

        @Test
        @DisplayName("Should return zero when user has no recipes")
        void shouldReturnZeroWhenUserHasNoRecipes() {
            // Arrange
            UUID userId = UUID.randomUUID();

            when(recipeService.count()).thenReturn(0);

            // Act
            int result = underTest.count();

            // Assert
            verify(recipeService).count();

            assertThat(result).isZero();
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
