package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.infrastructure.primary.dto.RecipeRequest;
import com.yumatic.backend.infrastructure.primary.dto.RecipeResponse;
import com.yumatic.backend.infrastructure.secondary.openai.client.OpenAiClient;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.util.Objects;

/**
 * REST controller for generating recipes using the OpenAI API.
 */
@RestController
@RequestMapping("/api/v1/recipes")
@Tag(name = "Recipes", description = "Endpoints for generating recipes using OpenAI API")
@RequiredArgsConstructor
public class RecipeController {

    private final OpenAiClient openAiClient;

    /**
     * Endpoint to generate a recipe based on user input.
     *
     * @param recipeRequest the request containing ingredients, dietary preferences, and calorie target.
     * @return a {@link RecipeResponse} object containing the generated recipe.
     */
    @Operation(
            summary = "Generate a recipe",
            description = "Generates a recipe based on provided ingredients, meal type, diet type, and calorie target.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successfully generated recipe",
                            content = @Content(schema = @Schema(implementation = RecipeResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid input data",
                            content = @Content
                    )
            }
    )
    @PostMapping
    public RecipeResponse generateRecipe(@Valid @RequestBody RecipeRequest recipeRequest, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, Objects.requireNonNull(bindingResult.getFieldError()).getDefaultMessage());
        }
        validateMealType(recipeRequest.getMealType());
        validateDietType(recipeRequest.getDietType());
        return openAiClient.generateRecipe(recipeRequest);
    }

    /**
     * Validates the provided meal type string by checking if it matches any {@link MealType} enum.
     *
     * @param mealType the meal type string to validate.
     * @throws ResponseStatusException if the meal type string does not match any valid {@link MealType} value.
     */
    private void validateMealType(String mealType) {
        try {
            MealType.valueOf(mealType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Meal type '" + mealType + "' is not valid.");
        }
    }

    /**
     * Validates the provided diet type string by checking if it matches any {@link DietType} enum.
     *
     * @param dietType the diet type string to validate.
     * @throws ResponseStatusException if the diet type string does not match any valid {@link DietType} value.
     */
    private void validateDietType(String dietType) {
        try {
            DietType.valueOf(dietType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Diet type '" + dietType + "' is not valid.");
        }
    }

}
