package com.recipy.backend.infrastructure.primary.controller;

import com.recipy.backend.domain.enums.DietType;
import com.recipy.backend.domain.enums.MealType;
import com.recipy.backend.infrastructure.primary.dto.RecipeRequest;
import com.recipy.backend.infrastructure.primary.dto.RecipeResponse;
import com.recipy.backend.infrastructure.secondary.openai.client.OpenAiClient;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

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
    @CrossOrigin(origins = "http://localhost:5173")
    public RecipeResponse generateRecipe(@Valid @RequestBody RecipeRequest recipeRequest, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, Objects.requireNonNull(bindingResult.getFieldError()).getDefaultMessage());
        }
        validateMealType(recipeRequest.getMealType());
        validateDietType(recipeRequest.getDietType());
        return openAiClient.generateRecipe(recipeRequest);
    }

    /**
     * Validates the provided meal type string by checking if it matches any MealType enum.
     *
     * @param mealType The meal type string to validate.
     * @throws ResponseStatusException if the meal type string does not match any valid MealType.
     */
    private void validateMealType(String mealType) {
        try {
            MealType.valueOf(mealType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Meal type '" + mealType + "' is not valid.");
        }
    }

    /**
     * Validates the provided diet type string by checking if it matches any DietType enum.
     *
     * @param dietType The diet type string to validate.
     * @throws ResponseStatusException if the diet type string does not match any valid DietType.
     */
    private void validateDietType(String dietType) {
        try {
            DietType.valueOf(dietType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Diet type '" + dietType + "' is not valid.");
        }
    }

}
