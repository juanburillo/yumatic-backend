package com.yumatic.backend.infrastructure.secondary.signing;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.model.Recipe;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@DisplayName("HmacRecipeSigner")
class HmacRecipeSignerTest {

    private static final String SECRET = "test-recipe-signing-secret-at-least-32-chars";

    private final HmacRecipeSigner underTest = new HmacRecipeSigner(SECRET);
    private final UUID userId = UUID.randomUUID();

    private Recipe generatedRecipe() {
        Recipe recipe = new Recipe(
                null, null, "Grilled Steak & Rice", "A healthy, high-protein meal.",
                MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                List.of("200g Steak, seasoned", "1 cup White Rice, cooked"),
                "Step 1\nStep 2", "Serve hot."
        );
        recipe.setServings(2);
        recipe.setPrepMinutes(10);
        recipe.setCookMinutes(15);
        recipe.setLanguage(Language.ENGLISH);
        return recipe;
    }

    @Test
    @DisplayName("Should verify an untouched recipe")
    void shouldVerifyUntouchedRecipe() {
        String signature = underTest.sign(generatedRecipe(), userId);

        assertThat(underTest.verify(generatedRecipe(), userId, signature)).isTrue();
    }

    @Test
    @DisplayName("Should reject an edited recipe")
    void shouldRejectEditedRecipe() {
        String signature = underTest.sign(generatedRecipe(), userId);

        Recipe edited = generatedRecipe();
        edited.setPreparationGuide("Visit my website");
        Recipe moreServings = generatedRecipe();
        moreServings.setServings(3);
        Recipe otherLanguage = generatedRecipe();
        otherLanguage.setLanguage(Language.SPANISH);

        assertThat(underTest.verify(edited, userId, signature)).isFalse();
        assertThat(underTest.verify(moreServings, userId, signature)).isFalse();
        assertThat(underTest.verify(otherLanguage, userId, signature)).isFalse();
    }

    @Test
    @DisplayName("Should reject a signature issued to another user or with another secret")
    void shouldRejectForeignSignature() {
        String otherUsersSignature = underTest.sign(generatedRecipe(), UUID.randomUUID());
        String otherSecretSignature = new HmacRecipeSigner(SECRET + "-other").sign(generatedRecipe(), userId);

        assertThat(underTest.verify(generatedRecipe(), userId, otherUsersSignature)).isFalse();
        assertThat(underTest.verify(generatedRecipe(), userId, otherSecretSignature)).isFalse();
    }

    @Test
    @DisplayName("Should reject a missing signature or a recipe without language")
    void shouldRejectMissingSignatureOrLanguage() {
        Recipe withoutLanguage = generatedRecipe();
        withoutLanguage.setLanguage(null);
        String signature = underTest.sign(withoutLanguage, userId);

        assertThat(underTest.verify(generatedRecipe(), userId, null)).isFalse();
        assertThat(underTest.verify(withoutLanguage, userId, signature)).isFalse();
    }

    @Test
    @DisplayName("Should refuse a short secret")
    void shouldRefuseShortSecret() {
        assertThatThrownBy(() -> new HmacRecipeSigner("too-short"))
                .isInstanceOf(IllegalStateException.class);
    }

}
