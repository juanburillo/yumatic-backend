package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.infrastructure.primary.dto.RecipeRequest;
import com.yumatic.backend.infrastructure.primary.dto.RecipeResponse;
import com.yumatic.backend.infrastructure.secondary.openai.client.OpenAiClient;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final OpenAiClient openAiClient;

    @PostMapping
    public RecipeResponse generateRecipe(@Valid @RequestBody RecipeRequest request) {
        validateMealType(request.getMealType());
        validateDietType(request.getDietType());
        return openAiClient.generateRecipe(request);
    }

    /**
     * Validates the provided {@code mealType} string by checking if it matches any {@link MealType} enum.
     */
    private void validateMealType(String mealType) {
        try {
            MealType.valueOf(mealType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid meal type: " + mealType);
        }
    }

    /**
     * Validates the provided {@code dietType} string by checking if it matches any {@link DietType} enum.
     */
    private void validateDietType(String dietType) {
        try {
            DietType.valueOf(dietType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid diet type: " + dietType);
        }
    }

}
