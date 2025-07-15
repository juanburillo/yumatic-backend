package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.service.RecipeService;
import com.yumatic.backend.infrastructure.primary.dto.*;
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

    private final RecipeService recipeService; // Persistence.

    private final OpenAiClient openAiClient; // Generation.

    @GetMapping
    public Object findRecipes(
            @RequestParam(required = false) UUID id,
            @RequestParam(required = false) UUID userId
    ) {
        // If id parameter is provided.
        if (id != null) {
            return toGetDto(recipeService.findById(id));
        }

        // If userId parameter is provided.
        if (userId != null) {
            return recipeService.findByUserId(userId)
                    .stream()
                    .map(this::toGetDto)
                    .toList();
        }

        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A parameter must be specified");
    }

    @PostMapping
    public SaveRecipeResponse save(@Valid @RequestBody SaveRecipeRequest recipe) {
        return toSaveDto(recipeService.save(toDomain(recipe)));
    }

    @DeleteMapping
    public void deleteById(@RequestParam UUID id) {
        recipeService.deleteById(id);
    }

    @PostMapping("/generate")
    public GenerateRecipeResponse generateRecipe(@Valid @RequestBody GenerateRecipeRequest request) {
        validateMealType(request.getMealType());
        validateDietType(request.getDietType());
        return openAiClient.generateRecipe(request);
    }

    private GetRecipeResponse toGetDto(Recipe domain) {
        return new GetRecipeResponse(
                domain.getId(),
                toGetDto(domain.getUser()),
                domain.getTitle(),
                domain.getDescription(),
                domain.getMealType(),
                domain.getDietType(),
                domain.getCalories(),
                domain.getIngredients().stream().map(Ingredient::getName).toList(),
                domain.getPreparationGuide(),
                domain.getFinalTips()
        );
    }

    private SaveRecipeResponse toSaveDto(Recipe domain) {
        return new SaveRecipeResponse(
                domain.getId(),
                toGetDto(domain.getUser()),
                domain.getTitle(),
                domain.getDescription(),
                domain.getMealType(),
                domain.getDietType(),
                domain.getCalories(),
                domain.getIngredients().stream().map(Ingredient::getName).toList(),
                domain.getPreparationGuide(),
                domain.getFinalTips()
        );
    }

    private GetUserResponse toGetDto(User domain) {
        return new GetUserResponse(
                domain.getId(),
                domain.getEmail(),
                domain.getName()
        );
    }

    private Recipe toDomain(SaveRecipeRequest dto) {
        validateMealType(dto.getMealType());
        validateDietType(dto.getDietType());
        return new Recipe(
                null, // Will be set automatically when saved.
                null, // Will be set in RecipeServiceImpl.
                dto.getTitle(),
                dto.getDescription(),
                MealType.valueOf(dto.getMealType()), // Will be improved.
                DietType.valueOf(dto.getDietType()), // Will be improved.
                dto.getCalories(),
                dto.getIngredients().stream().map(
                        ingredient -> new Ingredient(null, ingredient, null)
                ).toList(), // Will be improved.
                dto.getPreparationGuide(),
                dto.getFinalTips()
        );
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
