package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.infrastructure.primary.dto.GenerateRecipeRequest;
import com.yumatic.backend.infrastructure.primary.dto.GenerateRecipeResponse;
import com.yumatic.backend.infrastructure.secondary.openai.client.OpenAiClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecipeController")
class RecipeControllerTest {

    @Mock
    private OpenAiClient openAiClient;

    @InjectMocks
    private RecipeController underTest;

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

        when(openAiClient.generateRecipe(request)).thenReturn(response);

        // Act
        GenerateRecipeResponse result = underTest.generateRecipe(request);

        // Assert
        verify(openAiClient).generateRecipe(request);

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
        assertThatThrownBy(() -> underTest.generateRecipe(request))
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
        assertThatThrownBy(() -> underTest.generateRecipe(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessage("400 BAD_REQUEST \"Invalid diet type: " + invalidDietType + "\"");
    }

}
