package com.yumatic.backend.infrastructure.primary.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.infrastructure.primary.dto.RecipeRequest;
import com.yumatic.backend.infrastructure.primary.dto.RecipeResponse;
import com.yumatic.backend.infrastructure.secondary.openai.client.OpenAiClient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class RecipeControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private OpenAiClient openAiClient;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
    }

    @Test
    void testGenerateRecipe() throws Exception {
        // Arrange
        RecipeRequest recipeRequest = RecipeRequest.builder()
                .ingredients(List.of("Tomato", "Cheese", "Pasta"))
                .mealType(String.valueOf(MealType.DINNER))
                .dietType(String.valueOf(DietType.VEGETARIAN))
                .calories(600)
                .build();

        RecipeResponse recipeResponse = RecipeResponse.builder()
                .title("Vegetarian Pasta")
                .description("A delicious vegetarian pasta dish.")
                .mealType(MealType.DINNER)
                .dietType(DietType.VEGETARIAN)
                .calories(600)
                .ingredients(List.of("1 Tomato", "80g Cheese", "100g Pasta"))
                .preparationGuide("1. Boil pasta. 2. Add tomato sauce. 3. Top with cheese.")
                .finalTips("Serve with fresh basil.")
                .build();

        when(openAiClient.generateRecipe(recipeRequest)).thenReturn(recipeResponse);

        // Act & Assert
        mockMvc.perform(post("/api/v1/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(recipeRequest)))
                .andExpect(status().isOk())
                .andExpect(content().json(objectMapper.writeValueAsString(recipeResponse)));

        verify(openAiClient, times(1)).generateRecipe(any(RecipeRequest.class));
    }

    @Test
    void testInvalidRequestBodyReturns400() throws Exception {
        // Arrange
        RecipeRequest invalidRequest = RecipeRequest.builder()
                .ingredients(null)
                .mealType(null)
                .dietType(null)
                .calories(-100)
                .build();

        // Act & Assert
        mockMvc.perform(post("/api/v1/recipes")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidRequest)))
                .andExpect(status().isBadRequest());

        verify(openAiClient, never()).generateRecipe(any(RecipeRequest.class));
    }

}
