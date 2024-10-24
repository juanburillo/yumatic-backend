package com.recipy.backend.infrastructure.primary.controller;

import com.recipy.backend.infrastructure.primary.dto.RecipeRequest;
import com.recipy.backend.infrastructure.primary.dto.RecipeResponse;
import com.recipy.backend.infrastructure.secondary.openai.client.OpenAiClient;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for generating recipes using the OpenAI API.
 */
@RestController
@RequestMapping("/api/v1/recipes")
public class RecipeController {

    private final OpenAiClient openAiClient;

    public RecipeController(final OpenAiClient openAiClient) {
        this.openAiClient = openAiClient;
    }

    /**
     * Endpoint to generate a recipe based on user input.
     *
     * @param recipeRequest The request containing ingredients, dietary preferences, and calorie target.
     * @return A RecipeResponse object containing the generated recipe.
     */
    @PostMapping
    @CrossOrigin(origins = "http://localhost:5175")
    public RecipeResponse generateRecipe(@RequestBody RecipeRequest recipeRequest) {
        return openAiClient.generateRecipe(recipeRequest);
    }

}
