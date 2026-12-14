package com.yumatic.backend.infrastructure.mapper;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.IndexStatus;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.model.GeneratedRecipe;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.infrastructure.primary.dto.*;
import com.yumatic.backend.infrastructure.secondary.entity.RecipeEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class RecipeMapper {

    private RecipeMapper() {}

    public static Recipe toDomain(GenerateRecipeRequest dto) {
        validateMealType(dto.getMealType());
        dto.getDietTypes().forEach(RecipeMapper::validateDietType);
        return new Recipe(
                null,
                null,
                null,
                null,
                MealType.valueOf(dto.getMealType()),
                dto.getDietTypes().stream().map(DietType::valueOf).toList(),
                dto.getCalories(),
                dto.getIngredients(),
                null,
                null
        );
    }

    public static Recipe toDomain(GenerateRecipeResponse dto) {
        Recipe recipe = new Recipe(
                null,
                null,
                dto.getTitle(),
                dto.getDescription(),
                dto.getMealType(),
                dto.getDietTypes(),
                dto.getCalories(),
                dto.getIngredients(),
                dto.getPreparationGuide(),
                dto.getFinalTips()
        );
        recipe.setServings(dto.getServings());
        recipe.setPrepMinutes(dto.getPrepMinutes());
        recipe.setCookMinutes(dto.getCookMinutes());
        return recipe;
    }

    public static Recipe toDomain(SaveRecipeRequest dto) {
        validateMealType(dto.getMealType());
        dto.getDietTypes().forEach(RecipeMapper::validateDietType);
        Recipe recipe = new Recipe(
                null, // Will be set automatically when saved.
                null, // Will be set in RecipeServiceImpl.
                dto.getTitle(),
                dto.getDescription(),
                MealType.valueOf(dto.getMealType()), // Will be improved.
                dto.getDietTypes().stream().map(DietType::valueOf).toList(), // Will be improved.
                dto.getCalories(),
                dto.getIngredients(),
                dto.getPreparationGuide(),
                dto.getFinalTips()
        );
        recipe.setServings(dto.getServings());
        recipe.setPrepMinutes(dto.getPrepMinutes());
        recipe.setCookMinutes(dto.getCookMinutes());
        recipe.setLanguage(dto.getLanguage()); // Only trusted once the signature is verified.
        return recipe;
    }

    public static Recipe toDomain(RecipeEntity entity) {
        return new Recipe(
                entity.getId(),
                UserMapper.toDomain(entity.getUser()),
                entity.getTitle(),
                entity.getDescription(),
                entity.getMealType(),
                entity.getDietTypes(),
                entity.getCalories(),
                entity.getIngredients(),
                entity.getPreparationGuide(),
                entity.getFinalTips(),
                entity.getServings(),
                entity.getPrepMinutes(),
                entity.getCookMinutes(),
                entity.getLanguage(),
                entity.isVerified(),
                entity.getShareId(),
                entity.getSharedAt(),
                entity.getIndexStatus(),
                entity.getIndexReviewedAt()
        );
    }

    public static GenerateRecipeRequest toGenerateRequestDto(Recipe domain) {
        return new GenerateRecipeRequest(
                domain.getIngredients(),
                String.valueOf(domain.getMealType()),
                domain.getDietTypes().stream().map(String::valueOf).toList(),
                domain.getCalories()
        );
    }

    public static GenerateRecipeResponse toGenerateResponseDto(GeneratedRecipe generated) {
        Recipe domain = generated.recipe();
        return new GenerateRecipeResponse(
                domain.getTitle(),
                domain.getDescription(),
                domain.getMealType(),
                domain.getDietTypes(),
                domain.getCalories(),
                domain.getIngredients(),
                domain.getPreparationGuide(),
                domain.getFinalTips(),
                domain.getServings(),
                domain.getPrepMinutes(),
                domain.getCookMinutes(),
                domain.getLanguage(),
                generated.signature()
        );
    }

    public static GetRecipeResponse toGetDto(Recipe domain) {
        return new GetRecipeResponse(
                domain.getId(),
                UserMapper.toGetDto(domain.getUser()),
                domain.getTitle(),
                domain.getDescription(),
                domain.getMealType(),
                domain.getDietTypes(),
                domain.getCalories(),
                domain.getIngredients(),
                domain.getPreparationGuide(),
                domain.getFinalTips(),
                domain.getServings(),
                domain.getPrepMinutes(),
                domain.getCookMinutes(),
                domain.getLanguage(),
                domain.getShareId(),
                domain.isShareable(),
                domain.getIndexStatus()
        );
    }

    public static SaveRecipeResponse toSaveDto(Recipe domain) {
        return new SaveRecipeResponse(
                domain.getId(),
                UserMapper.toGetDto(domain.getUser()),
                domain.getTitle(),
                domain.getDescription(),
                domain.getMealType(),
                domain.getDietTypes(),
                domain.getCalories(),
                domain.getIngredients(),
                domain.getPreparationGuide(),
                domain.getFinalTips(),
                domain.getServings(),
                domain.getPrepMinutes(),
                domain.getCookMinutes(),
                domain.getLanguage(),
                domain.getShareId(),
                domain.isShareable(),
                domain.getIndexStatus()
        );
    }

    public static RecipeEntity toEntity(Recipe domain) {
        return new RecipeEntity(
                domain.getId(),
                UserMapper.toEntity(domain.getUser()),
                domain.getTitle(),
                domain.getDescription(),
                domain.getMealType(),
                domain.getDietTypes(),
                domain.getCalories(),
                domain.getIngredients(),
                domain.getPreparationGuide(),
                domain.getFinalTips(),
                null, // createdAt — set automatically by Hibernate on insert.
                domain.getLanguage(),
                domain.getServings(),
                domain.getPrepMinutes(),
                domain.getCookMinutes(),
                domain.isVerified(),
                domain.getShareId(),
                domain.getSharedAt(),
                domain.getIndexStatus(),
                domain.getIndexReviewedAt()
        );
    }

    public static PublicRecipeResponse toPublicDto(Recipe domain) {
        return new PublicRecipeResponse(
                domain.getShareId(),
                domain.getTitle(),
                domain.getDescription(),
                domain.getMealType(),
                domain.getDietTypes(),
                domain.getCalories(),
                domain.getIngredients(),
                domain.getPreparationGuide(),
                domain.getFinalTips(),
                domain.getServings(),
                domain.getPrepMinutes(),
                domain.getCookMinutes(),
                domain.getLanguage(),
                domain.getIndexStatus() == IndexStatus.APPROVED,
                domain.getSharedAt()
        );
    }

    public static IndexedRecipeResponse toIndexedDto(Recipe domain) {
        return new IndexedRecipeResponse(
                domain.getShareId(),
                domain.getTitle(),
                domain.getLanguage(),
                domain.getIndexReviewedAt()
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
