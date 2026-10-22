package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.IndexStatus;
import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.RecipeService;
import com.yumatic.backend.infrastructure.primary.dto.IndexedRecipeResponse;
import com.yumatic.backend.infrastructure.primary.dto.PublicRecipeResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("PublicRecipeController")
class PublicRecipeControllerTest {

    @Mock
    private RecipeService recipeService;

    @InjectMocks
    private PublicRecipeController underTest;

    private Recipe sharedRecipe(IndexStatus indexStatus) {
        Recipe recipe = new Recipe(
                UUID.randomUUID(),
                new User(UUID.randomUUID(), "owner@example.com", "Owner", "Password123", (byte) 3, null, false, null, null, null),
                "Tortilla de patatas", "Clásica y jugosa.",
                MealType.DINNER, List.of(DietType.VEGETARIAN), 450,
                List.of("4 huevos", "3 patatas"), "Paso 1\nPaso 2", "Sírvela templada."
        );
        recipe.setLanguage(Language.SPANISH);
        recipe.setVerified(true);
        recipe.setShareId("abc123def4");
        recipe.setSharedAt(Instant.parse("2026-10-01T10:00:00Z"));
        recipe.setIndexStatus(indexStatus);
        return recipe;
    }

    @Test
    @DisplayName("Should return the shared recipe without any owner data")
    void shouldReturnSharedRecipeWithoutOwnerData() {
        when(recipeService.findShared("abc123def4")).thenReturn(sharedRecipe(IndexStatus.PENDING));

        PublicRecipeResponse result = underTest.findShared("abc123def4");

        assertThat(result.getTitle()).isEqualTo("Tortilla de patatas");
        assertThat(result.getLanguage()).isEqualTo(Language.SPANISH);
        assertThat(result.isIndexable()).isFalse();
        assertThat(Arrays.stream(PublicRecipeResponse.class.getDeclaredFields()).map(field -> field.getName()))
                .doesNotContain("id", "user", "verified");
    }

    @Test
    @DisplayName("Should mark approved recipes as indexable")
    void shouldMarkApprovedRecipesAsIndexable() {
        when(recipeService.findShared("abc123def4")).thenReturn(sharedRecipe(IndexStatus.APPROVED));

        assertThat(underTest.findShared("abc123def4").isIndexable()).isTrue();
    }

    @Test
    @DisplayName("Should list indexable recipes for the sitemap")
    void shouldListIndexableRecipes() {
        Recipe recipe = sharedRecipe(IndexStatus.APPROVED);
        recipe.setIndexReviewedAt(Instant.parse("2026-10-02T10:00:00Z"));
        when(recipeService.findIndexable()).thenReturn(List.of(recipe));

        List<IndexedRecipeResponse> result = underTest.findIndexable();

        assertThat(result).singleElement()
                .extracting(IndexedRecipeResponse::getShareId, IndexedRecipeResponse::getLanguage,
                        IndexedRecipeResponse::getReviewedAt)
                .containsExactly("abc123def4", Language.SPANISH, Instant.parse("2026-10-02T10:00:00Z"));
    }

}
