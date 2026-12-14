package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.IndexStatus;
import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.exception.NoGenerationTokensLeftException;
import com.yumatic.backend.domain.exception.RecipeGenerationFailedException;
import com.yumatic.backend.domain.exception.RecipeNotFoundException;
import com.yumatic.backend.domain.exception.RecipeNotShareableException;
import com.yumatic.backend.domain.exception.SavedRecipesLimitReachedException;
import com.yumatic.backend.domain.model.GeneratedRecipe;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.RecipeRepository;
import com.yumatic.backend.domain.service.AuthenticatedUserProvider;
import com.yumatic.backend.domain.service.GenerationClient;
import com.yumatic.backend.domain.service.RecipeSigner;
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
    private AuthenticatedUserProvider authUserProvider;

    @Mock
    private RecipeSigner recipeSigner;

    @InjectMocks
    private RecipeServiceImpl underTest;

    @Nested
    @DisplayName("generate()")
    class GenerateTests {

        private final User freeUser = new User(UUID.randomUUID(), "free@example.com", "Free User", "Password123", (byte) 3, null, false, null, null, null);
        private final User proUser = new User(UUID.randomUUID(), "pro@example.com", "Pro User", "Password123", (byte) 0, null, true, null, null, null);

        @Test
        @DisplayName("Should return generated recipe for pro user without checking tokens")
        void shouldReturnGeneratedRecipeForProUserWithoutCheckingTokens() {
            // Arrange
            Recipe recipeRequest = new Recipe(
                    null, null, null, null,
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    List.of("Steak"),
                    null, null
            );

            Recipe recipeResponse = new Recipe(
                    null, null, "Steak", "Description",
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    List.of("200g Steak, seasoned"),
                    "Preparation", "Serve Hot"
            );

            when(userService.getAuthenticatedUser()).thenReturn(proUser);
            when(generationClient.generateRecipe(recipeRequest, Language.ENGLISH)).thenReturn(recipeResponse);
            when(recipeSigner.sign(recipeResponse, proUser.getId())).thenReturn("signature");

            // Act
            GeneratedRecipe result = underTest.generate(recipeRequest, Language.ENGLISH);

            // Assert
            verify(userService).getAuthenticatedUser();
            verify(userService, never()).hasGenerationTokens();
            verify(generationClient).generateRecipe(recipeRequest, Language.ENGLISH);

            assertThat(result.recipe()).isEqualTo(recipeResponse);
            assertThat(result.recipe().getLanguage()).isEqualTo(Language.ENGLISH);
            assertThat(result.signature()).isEqualTo("signature");
        }

        @Test
        @DisplayName("Should return generated recipe if free user has enough tokens")
        void shouldReturnGeneratedRecipeIfUserHasEnoughTokens() {
            // Arrange
            Recipe recipeRequest = new Recipe(
                    null, null, null, null,
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    List.of("Steak"),
                    null, null
            );

            Recipe recipeResponse = new Recipe(
                    null, null, "Steak", "Description",
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    List.of("200g Steak, seasoned"),
                    "Preparation", "Serve Hot"
            );

            when(userService.getAuthenticatedUser()).thenReturn(freeUser);
            when(userService.hasGenerationTokens()).thenReturn(true);
            when(generationClient.generateRecipe(recipeRequest, Language.ENGLISH)).thenReturn(recipeResponse);
            when(recipeSigner.sign(recipeResponse, freeUser.getId())).thenReturn("signature");

            // Act
            GeneratedRecipe result = underTest.generate(recipeRequest, Language.ENGLISH);

            // Assert
            verify(userService).hasGenerationTokens();
            verify(generationClient).generateRecipe(recipeRequest, Language.ENGLISH);

            assertThat(result.recipe()).isEqualTo(recipeResponse);
            assertThat(result.signature()).isEqualTo("signature");
        }

        @Test
        @DisplayName("Should throw RecipeGenerationFailedException when generation client returns null")
        void shouldThrowRecipeGenerationFailedExceptionWhenGenerationClientReturnsNull() {
            // Arrange
            when(userService.getAuthenticatedUser()).thenReturn(freeUser);
            when(userService.hasGenerationTokens()).thenReturn(true);
            when(generationClient.generateRecipe(any(Recipe.class), any(Language.class))).thenReturn(null);

            // Act & Assert
            assertThatThrownBy(() -> underTest.generate(new Recipe(), Language.ENGLISH))
                    .isInstanceOf(RecipeGenerationFailedException.class)
                    .hasMessage("Recipe generation failed. Please try again.");

            verify(userService).hasGenerationTokens();
            verify(generationClient).generateRecipe(any(Recipe.class), any(Language.class));
            verify(userService).restoreGenerationToken();
        }

        @Test
        @DisplayName("Should restore the token when the generation client fails")
        void shouldRestoreTokenWhenGenerationClientFails() {
            when(userService.getAuthenticatedUser()).thenReturn(freeUser);
            when(userService.hasGenerationTokens()).thenReturn(true);
            when(generationClient.generateRecipe(any(Recipe.class), any(Language.class)))
                    .thenThrow(new IllegalStateException("OpenAI unavailable"));

            assertThatThrownBy(() -> underTest.generate(new Recipe(), Language.ENGLISH))
                    .isInstanceOf(IllegalStateException.class)
                    .hasMessage("OpenAI unavailable");

            verify(userService).restoreGenerationToken();
        }

        @Test
        @DisplayName("Should throw NoGenerationTokensLeftException when free user has no tokens left")
        void shouldThrowNoGenerationTokensLeftExceptionWhenUserHasNotEnoughTokens() {
            // Arrange
            when(userService.getAuthenticatedUser()).thenReturn(freeUser);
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
                    null,
                    false,
                    null,
                    null,
                    null
            );
            List<String> ingredients = List.of("200g Steak, grilled", "1 cup White Rice");

            Recipe expectedRecipe = new Recipe(
                    id, user,
                    "Grilled Steak & Rice",
                    "A healthy, high-protein meal.",
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    ingredients,
                    "Step 1... Step 2...",
                    "Serve hot."
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.of(expectedRecipe));

            // Act
            Recipe result = underTest.findById(id);

            // Assert
            verify(recipeRepository).findByIdAndUserId(id, user.getId());

            assertThat(result)
                    .isNotNull()
                    .satisfies(recipe -> {
                        assertThat(recipe.getId()).isEqualTo(id);
                        assertThat(recipe.getUser()).isEqualTo(user);
                        assertThat(recipe.getMealType()).isEqualTo(MealType.LUNCH);
                        assertThat(recipe.getDietTypes()).isEqualTo(List.of(DietType.OMNIVORE));
                        assertThat(recipe.getIngredients()).isEqualTo(ingredients);
                    });
        }

        @Test
        @DisplayName("Should hide a missing or foreign recipe")
        void shouldHideMissingOrForeignRecipe() {
            // Arrange
            UUID nonExistentId = UUID.randomUUID();
            User user = new User(UUID.randomUUID(), "user@example.com", "Test User", "TestPassword123", (byte) 3, null, false, null, null, null);

            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.findByIdAndUserId(nonExistentId, user.getId())).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> underTest.findById(nonExistentId))
                    .isInstanceOf(RecipeNotFoundException.class)
                    .hasMessage("Recipe not found: " + nonExistentId);

            verify(recipeRepository).findByIdAndUserId(nonExistentId, user.getId());
        }
    }

    @Nested
    @DisplayName("findAll()")
    class FindByUserIdTests {

        private final User freeUser = new User(UUID.randomUUID(), "free@example.com", "Free User", "Password123", (byte) 3, null, false, null, null, null);
        private final User proUser = new User(UUID.randomUUID(), "pro@example.com", "Pro User", "Password123", (byte) 0, null, true, null, null, null);

        @Test
        @DisplayName("Should return limited recipes for free user when user ID is provided")
        void shouldReturnLimitedRecipesForFreeUserWhenUserIdIsProvided() {
            // Arrange
            List<Recipe> recipes = List.of(
                    new Recipe(UUID.randomUUID(), freeUser, "Recipe 1", "Description 1", MealType.LUNCH, List.of(DietType.OMNIVORE), 500, List.of("200g Chicken Breast, grilled"), "Preparation Guide", "Final Tips"),
                    new Recipe(UUID.randomUUID(), freeUser, "Recipe 2", "Description 2", MealType.DINNER, List.of(DietType.VEGAN), 500, List.of("1 cup White Rice, cooked"), "Preparation Guide", "Final Tips")
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(freeUser);
            when(recipeRepository.findByUserId(freeUser.getId(), 10)).thenReturn(recipes);

            // Act
            List<Recipe> result = underTest.findAll();

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(recipeRepository).findByUserId(freeUser.getId(), 10);

            assertThat(result).hasSize(2).isEqualTo(recipes);
        }

        @Test
        @DisplayName("Should return all recipes for pro user when user ID is provided")
        void shouldReturnAllRecipesForProUserWhenUserIdIsProvided() {
            // Arrange
            List<Recipe> recipes = List.of(
                    new Recipe(UUID.randomUUID(), proUser, "Recipe 1", "Description 1", MealType.LUNCH, List.of(DietType.OMNIVORE), 500, List.of("200g Chicken Breast, grilled"), "Preparation Guide", "Final Tips")
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(proUser);
            when(recipeRepository.findByUserId(proUser.getId())).thenReturn(recipes);

            // Act
            List<Recipe> result = underTest.findAll();

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(recipeRepository).findByUserId(proUser.getId());

            assertThat(result).hasSize(1).isEqualTo(recipes);
        }

        @Test
        @DisplayName("Should return limited recipes for authenticated free user when no user ID is provided")
        void shouldReturnLimitedRecipesForAuthenticatedFreeUserWhenNoUserIdIsProvided() {
            // Arrange
            List<Recipe> recipes = List.of(
                    new Recipe(UUID.randomUUID(), freeUser, "Recipe 1", "Description 1", MealType.LUNCH, List.of(DietType.OMNIVORE), 500, List.of("200g Chicken Breast, grilled"), "Preparation Guide", "Final Tips")
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(freeUser);
            when(recipeRepository.findByUserId(freeUser.getId(), 10)).thenReturn(recipes);

            // Act
            List<Recipe> result = underTest.findAll();

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(recipeRepository).findByUserId(freeUser.getId(), 10);

            assertThat(result).hasSize(1).isEqualTo(recipes);
        }

        @Test
        @DisplayName("Should return all recipes for authenticated pro user when no user ID is provided")
        void shouldReturnAllRecipesForAuthenticatedProUserWhenNoUserIdIsProvided() {
            // Arrange
            List<Recipe> recipes = List.of(
                    new Recipe(UUID.randomUUID(), proUser, "Recipe 1", "Description 1", MealType.LUNCH, List.of(DietType.OMNIVORE), 500, List.of("200g Chicken Breast, grilled"), "Preparation Guide", "Final Tips")
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(proUser);
            when(recipeRepository.findByUserId(proUser.getId())).thenReturn(recipes);

            // Act
            List<Recipe> result = underTest.findAll();

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(recipeRepository).findByUserId(proUser.getId());

            assertThat(result).hasSize(1).isEqualTo(recipes);
        }

        @Test
        @DisplayName("Should return empty list when free user has no recipes")
        void shouldReturnEmptyListWhenFreeUserHasNoRecipes() {
            // Arrange
            when(authUserProvider.getAuthenticatedUser()).thenReturn(freeUser);
            when(recipeRepository.findByUserId(freeUser.getId(), 10)).thenReturn(List.of());

            // Act
            List<Recipe> result = underTest.findAll();

            // Assert
            verify(recipeRepository).findByUserId(freeUser.getId(), 10);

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
                    null,
                    true,
                    null,
                    null,
                    null
            );

            List<String> ingredients = List.of("200g Ground Beef, browned");

            Recipe recipeToSave = new Recipe(
                    null, null, "Recipe", "Description",
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    ingredients, "Preparation Guide", "Final Tips"
            );

            Recipe expectedRecipe = new Recipe(
                    id, user, "Recipe", "Description",
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    ingredients, "Preparation Guide", "Final Tips"
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeSigner.verify(recipeToSave, user.getId(), "signature")).thenReturn(true);
            when(recipeRepository.save(recipeToSave)).thenReturn(expectedRecipe);

            // Act
            Recipe result = underTest.save(recipeToSave, "signature");

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(recipeRepository).save(recipeToSave);
            assertThat(recipeToSave.isVerified()).isTrue();

            assertThat(result)
                    .extracting(Recipe::getId, Recipe::getUser, Recipe::getIngredients)
                    .containsExactly(id, user, ingredients);
        }

        @Test
        @DisplayName("Should throw SavedRecipesLimitReachedException when free-plan user tries to save a recipe having reached the limit")
        void shouldThrowSavedRecipesLimitReachedExceptionWhenFreePlanUserTriesToSaveRecipeHavingReachedTheLimit() {
            // Arrange
            User user = new User(
                    UUID.randomUUID(),
                    "test@example.com",
                    "Test User",
                    "TestPassword123",
                    (byte) 3,
                    null,
                    false,
                    null,
                    null,
                    null
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.countByUserId(user.getId())).thenReturn(10);

            // Act & Assert
            assertThatThrownBy(() -> underTest.save(new Recipe(), null))
                    .isInstanceOf(SavedRecipesLimitReachedException.class)
                    .hasMessage("You cannot save more recipes. The limit was reached.");

            verify(authUserProvider).getAuthenticatedUser();
            verify(recipeRepository).countByUserId(user.getId());
            verify(recipeRepository, never()).save(any(Recipe.class));
        }

        @Test
        @DisplayName("Should save an altered or unsigned recipe as unverified")
        void shouldSaveAlteredRecipeAsUnverified() {
            // Arrange
            User user = new User(UUID.randomUUID(), "test@example.com", "Test User", "TestPassword123", (byte) 3, null, true, null, null, null);
            Recipe recipeToSave = new Recipe(
                    null, null, "Recipe", "Description",
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    List.of("200g Ground Beef, browned"), "Preparation Guide", "Final Tips"
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeSigner.verify(recipeToSave, user.getId(), "forged")).thenReturn(false);
            when(recipeRepository.save(recipeToSave)).thenReturn(recipeToSave);

            // Act
            underTest.save(recipeToSave, "forged");

            // Assert
            assertThat(recipeToSave.isVerified()).isFalse();
        }
    }

    @Nested
    @DisplayName("share()")
    class ShareTests {

        private final User user = new User(UUID.randomUUID(), "user@example.com", "Test User", "Password123", (byte) 3, null, false, null, null, null);

        private Recipe ownedRecipe(boolean verified, Language language) {
            Recipe recipe = new Recipe(
                    UUID.randomUUID(), user, "Recipe", "Description",
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    List.of("200g Ground Beef, browned"), "Preparation Guide", "Final Tips"
            );
            recipe.setVerified(verified);
            recipe.setLanguage(language);
            return recipe;
        }

        @Test
        @DisplayName("Should give a verified recipe a share id and queue it for review")
        void shouldShareVerifiedRecipe() {
            // Arrange
            Recipe recipe = ownedRecipe(true, Language.SPANISH);
            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.findByIdAndUserId(recipe.getId(), user.getId())).thenReturn(Optional.of(recipe));
            when(recipeRepository.existsByShareId(anyString())).thenReturn(false);
            when(recipeRepository.save(recipe)).thenReturn(recipe);

            // Act
            Recipe result = underTest.share(recipe.getId());

            // Assert
            assertThat(result.getShareId()).matches("[a-z0-9]{10}");
            assertThat(result.getSharedAt()).isNotNull();
            assertThat(result.getIndexStatus()).isEqualTo(IndexStatus.PENDING);
        }

        @Test
        @DisplayName("Should keep the existing share id when sharing again")
        void shouldKeepExistingShareId() {
            // Arrange
            Recipe recipe = ownedRecipe(true, Language.ENGLISH);
            recipe.setShareId("abc123def4");
            recipe.setIndexStatus(IndexStatus.APPROVED);
            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.findByIdAndUserId(recipe.getId(), user.getId())).thenReturn(Optional.of(recipe));

            // Act
            Recipe result = underTest.share(recipe.getId());

            // Assert
            assertThat(result.getShareId()).isEqualTo("abc123def4");
            assertThat(result.getIndexStatus()).isEqualTo(IndexStatus.APPROVED);
            verify(recipeRepository, never()).save(any(Recipe.class));
        }

        @Test
        @DisplayName("Should refuse to share an unverified recipe")
        void shouldRefuseUnverifiedRecipe() {
            // Arrange
            Recipe recipe = ownedRecipe(false, Language.ENGLISH);
            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.findByIdAndUserId(recipe.getId(), user.getId())).thenReturn(Optional.of(recipe));

            // Act & Assert
            assertThatThrownBy(() -> underTest.share(recipe.getId()))
                    .isInstanceOf(RecipeNotShareableException.class);
            verify(recipeRepository, never()).save(any(Recipe.class));
        }

        @Test
        @DisplayName("Should refuse to share a recipe without a language")
        void shouldRefuseRecipeWithoutLanguage() {
            // Arrange
            Recipe recipe = ownedRecipe(true, null);
            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.findByIdAndUserId(recipe.getId(), user.getId())).thenReturn(Optional.of(recipe));

            // Act & Assert
            assertThatThrownBy(() -> underTest.share(recipe.getId()))
                    .isInstanceOf(RecipeNotShareableException.class);
        }

        @Test
        @DisplayName("Should not share someone else's recipe")
        void shouldNotShareForeignRecipe() {
            // Arrange
            UUID id = UUID.randomUUID();
            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> underTest.share(id)).isInstanceOf(RecipeNotFoundException.class);
        }

        @Test
        @DisplayName("Should clear the share id and review state when unsharing")
        void shouldUnshareRecipe() {
            // Arrange
            Recipe recipe = ownedRecipe(true, Language.ENGLISH);
            recipe.setShareId("abc123def4");
            recipe.setIndexStatus(IndexStatus.APPROVED);
            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.findByIdAndUserId(recipe.getId(), user.getId())).thenReturn(Optional.of(recipe));

            // Act
            underTest.unshare(recipe.getId());

            // Assert
            verify(recipeRepository).save(recipe);
            assertThat(recipe.getShareId()).isNull();
            assertThat(recipe.getSharedAt()).isNull();
            assertThat(recipe.getIndexStatus()).isEqualTo(IndexStatus.NONE);
        }
    }

    @Nested
    @DisplayName("findShared()")
    class FindSharedTests {

        @Test
        @DisplayName("Should return the shared recipe")
        void shouldReturnSharedRecipe() {
            // Arrange
            Recipe recipe = new Recipe();
            recipe.setShareId("abc123def4");
            when(recipeRepository.findByShareId("abc123def4")).thenReturn(Optional.of(recipe));

            // Act & Assert
            assertThat(underTest.findShared("abc123def4")).isSameAs(recipe);
        }

        @Test
        @DisplayName("Should throw RecipeNotFoundException for an unknown share id")
        void shouldThrowForUnknownShareId() {
            // Arrange
            when(recipeRepository.findByShareId("missing")).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> underTest.findShared("missing"))
                    .isInstanceOf(RecipeNotFoundException.class)
                    .hasMessage("Recipe not found: missing");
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
            User user = new User(userId, "user@example.com", "Test User", "Password123", (byte) 3, null, false, null, null, null);

            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.countByUserId(userId)).thenReturn(5);

            // Act
            int result = underTest.count();

            // Assert
            verify(recipeRepository).countByUserId(userId);

            assertThat(result).isEqualTo(5);
        }

        @Test
        @DisplayName("Should return zero when user has no recipes")
        void shouldReturnZeroWhenUserHasNoRecipes() {
            // Arrange
            UUID userId = UUID.randomUUID();
            User user = new User(userId, "user@example.com", "Test User", "Password123", (byte) 3, null, false, null, null, null);

            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.countByUserId(userId)).thenReturn(0);

            // Act
            int result = underTest.count();

            // Assert
            verify(recipeRepository).countByUserId(userId);

            assertThat(result).isZero();
        }

        @Test
        @DisplayName("Should return recipe count for authenticated user when no user ID is provided")
        void shouldReturnRecipeCountForAuthenticatedUserWhenNoUserIdIsProvided() {
            // Arrange
            User user = new User(UUID.randomUUID(), "user@example.com", "Test User", "Password123", (byte) 3, null, false, null, null, null);

            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.countByUserId(user.getId())).thenReturn(3);

            // Act
            int result = underTest.count();

            // Assert
            verify(authUserProvider).getAuthenticatedUser();
            verify(recipeRepository).countByUserId(user.getId());

            assertThat(result).isEqualTo(3);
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
                    new User(UUID.randomUUID(), "test@example.com", "Test User", "TestPassword123", (byte) 3, null, false, null, null, null),
                    "Recipe", "Description",
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    List.of("200g Ground Beef, browned"),
                    "Preparation Guide", "Final Tips"
            );

            when(authUserProvider.getAuthenticatedUser()).thenReturn(recipe.getUser());
            when(recipeRepository.findByIdAndUserId(id, recipe.getUser().getId())).thenReturn(Optional.of(recipe));
            doNothing().when(recipeRepository).deleteById(id);

            // Act
            underTest.deleteById(id);

            // Assert
            verify(recipeRepository).findByIdAndUserId(id, recipe.getUser().getId());
            verify(recipeRepository).deleteById(id);
        }

        @Test
        @DisplayName("Should not delete a missing or foreign recipe")
        void shouldNotDeleteMissingOrForeignRecipe() {
            // Arrange
            UUID id = UUID.randomUUID();
            User user = new User(UUID.randomUUID(), "user@example.com", "Test User", "TestPassword123", (byte) 3, null, false, null, null, null);

            when(authUserProvider.getAuthenticatedUser()).thenReturn(user);
            when(recipeRepository.findByIdAndUserId(id, user.getId())).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> underTest.deleteById(id))
                    .isInstanceOf(RecipeNotFoundException.class)
                    .hasMessage("Recipe not found: " + id);

            verify(recipeRepository).findByIdAndUserId(id, user.getId());
        }
    }

}
