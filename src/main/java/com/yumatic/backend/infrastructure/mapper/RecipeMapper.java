package com.yumatic.backend.infrastructure.mapper;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.infrastructure.primary.dto.*;
import com.yumatic.backend.infrastructure.secondary.entity.RecipeEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class RecipeMapper {

    private RecipeMapper() {}

    public static Recipe toDomain(GenerateRecipeRequest dto) {
        validateMealType(dto.getMealType());
        validateDietType(dto.getDietType());
        return new Recipe(
                null,
                null,
                null,
                null,
                MealType.valueOf(dto.getMealType()),
                DietType.valueOf(dto.getDietType()),
                dto.getCalories(),
                dto.getIngredients().stream().map(
                        ingredient -> new Ingredient(null, ingredient, null)
                ).toList(), // Will be improved.
                null,
                null
        );
    }

    public static Recipe toDomain(GenerateRecipeResponse dto) {
        return new Recipe(
                null,
                null,
                dto.getTitle(),
                dto.getDescription(),
                dto.getMealType(),
                dto.getDietType(),
                dto.getCalories(),
                dto.getIngredients().stream().map(
                        ingredient -> new Ingredient(null, ingredient, null)
                ).toList(), // Will be improved.
                dto.getPreparationGuide(),
                dto.getFinalTips()
        );
    }

    public static Recipe toDomain(SaveRecipeRequest dto) {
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

    public static Recipe toDomain(RecipeEntity entity) {
        return new Recipe(
                entity.getId(),
                UserMapper.toDomain(entity.getUser()),
                entity.getTitle(),
                entity.getDescription(),
                entity.getMealType(),
                entity.getDietType(),
                entity.getCalories(),
                entity.getIngredients().stream().map(IngredientMapper::toDomain).toList(),
                entity.getPreparationGuide(),
                entity.getFinalTips()
        );
    }

    public static GenerateRecipeRequest toGenerateRequestDto(Recipe domain) {
        return new GenerateRecipeRequest(
                domain.getIngredients().stream().map(Ingredient::getName).toList(),
                String.valueOf(domain.getMealType()),
                String.valueOf(domain.getDietType()),
                domain.getCalories()
        );
    }

    public static GenerateRecipeResponse toGenerateResponseDto(Recipe domain) {
        return new GenerateRecipeResponse(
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

    public static GetRecipeResponse toGetDto(Recipe domain) {
        return new GetRecipeResponse(
                domain.getId(),
                UserMapper.toGetDto(domain.getUser()),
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

    public static SaveRecipeResponse toSaveDto(Recipe domain) {
        return new SaveRecipeResponse(
                domain.getId(),
                UserMapper.toGetDto(domain.getUser()),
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

    public static RecipeEntity toEntity(Recipe domain) {
        return new RecipeEntity(
                domain.getId(),
                UserMapper.toEntity(domain.getUser()),
                domain.getTitle(),
                domain.getDescription(),
                domain.getMealType(),
                domain.getDietType(),
                domain.getCalories(),
                domain.getIngredients().stream().map(IngredientMapper::toEntity).toList(),
                domain.getPreparationGuide(),
                domain.getFinalTips()
        );
    }

    /**
     * Validates the provided {@code mealType} string by checking if it matches any {@link MealType} enum.
     */
    public static void validateMealType(String mealType) {
        try {
            MealType.valueOf(mealType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid meal type: " + mealType);
        }
    }

    /**
     * Validates the provided {@code dietType} string by checking if it matches any {@link DietType} enum.
     */
    public static void validateDietType(String dietType) {
        try {
            DietType.valueOf(dietType.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid diet type: " + dietType);
        }
    }

}
