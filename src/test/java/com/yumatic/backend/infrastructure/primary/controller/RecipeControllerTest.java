package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.infrastructure.primary.dto.RecipeRequest;
import com.yumatic.backend.infrastructure.primary.dto.RecipeResponse;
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
public class RecipeControllerTest {

    @Mock
    private OpenAiClient openAiClient;

    @InjectMocks
    private RecipeController underTest;

    @Test
    @DisplayName("Should generate recipe correctly")
    void shouldGenerateRecipeCorrectly() {
        // Arrange
        RecipeRequest request = RecipeRequest.builder()
                .ingredients(List.of("Chicken", "Rice"))
                .mealType("LUNCH")
                .dietType("OMNIVORE")
                .calories(600)
                .build();

        RecipeResponse response = RecipeResponse.builder()
                .title("Grilled Chicken & Rice")
                .description("A healthy, high-protein meal.")
                .mealType(MealType.LUNCH)
                .dietType(DietType.OMNIVORE)
                .calories(600)
                .ingredients(List.of("Chicken", "Rice"))
                .preparationGuide("Step 1\nStep 2")
                .finalTips("Serve hot.")
                .build();

        when(openAiClient.generateRecipe(request)).thenReturn(response);

        // Act
        RecipeResponse result = underTest.generateRecipe(request);

        // Assert
        verify(openAiClient).generateRecipe(request);

        assertThat(result)
                .isNotNull()
                .extracting(RecipeResponse::getTitle, RecipeResponse::getCalories)
                .containsExactly("Grilled Chicken & Rice", 600);
    }

    @Test
    @DisplayName("Should fail recipe generation when meal type is not valid")
    void shouldFailRecipeGenerationWhenMealTypeIsNotValid() {
        // Arrange
        String invalidMealType = "INVALID_MEAL_TYPE";

        RecipeRequest request = RecipeRequest.builder()
                .ingredients(List.of("Chicken", "Rice"))
                .mealType(invalidMealType)
                .dietType("OMNIVORE")
                .calories(600)
                .build();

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

        RecipeRequest request = RecipeRequest.builder()
                .ingredients(List.of("Chicken", "Rice"))
                .mealType("LUNCH")
                .dietType(invalidDietType)
                .calories(600)
                .build();

        // Act & Assert
        assertThatThrownBy(() -> underTest.generateRecipe(request))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessage("400 BAD_REQUEST \"Invalid diet type: " + invalidDietType + "\"");
    }

}
