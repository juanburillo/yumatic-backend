package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.service.RecipeService;
import com.yumatic.backend.infrastructure.primary.dto.GenerateRecipeRequest;
import com.yumatic.backend.infrastructure.primary.dto.GenerateRecipeResponse;
import com.yumatic.backend.infrastructure.secondary.openai.client.OpenAiClient;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@RestController
@RequestMapping("/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService;

    private final OpenAiClient openAiClient;

    @GetMapping
    public Object findById(@RequestParam UUID id) {
        return recipeService.findById(id);
    }

    @GetMapping
    public Object findByUserId(@RequestParam UUID userId) {
        return recipeService.findByUserId(userId);
    }

    @PostMapping
    public Object save(@RequestBody Recipe recipe) {
        return recipeService.save(recipe);
    }

    @DeleteMapping
    public Object deleteById(@RequestParam UUID id) {
        return recipeService.deleteById(id);
    }

    @PostMapping("/generate")
    public GenerateRecipeResponse generateRecipe(@Valid @RequestBody GenerateRecipeRequest request) {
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
