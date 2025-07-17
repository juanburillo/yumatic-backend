package com.yumatic.backend.infrastructure.mapper;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.infrastructure.primary.dto.GetIngredientResponse;
import com.yumatic.backend.infrastructure.secondary.entity.IngredientEntity;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

public class IngredientMapper {

    private IngredientMapper() {}

    public static Ingredient toDomain(IngredientEntity entity) {
        return new Ingredient(
                entity.getId(),
                entity.getName(),
                entity.getCategory()
        );
    }

    public static GetIngredientResponse toDto(Ingredient domain) {
        return new GetIngredientResponse(
                domain.getId(),
                domain.getName(),
                domain.getCategory()
        );
    }

    public static IngredientEntity toEntity(Ingredient domain) {
        return new IngredientEntity(
                domain.getId(),
                domain.getName(),
                domain.getCategory()
        );
    }

    /**
     * Validates the provided {@code category} string by converting it to an {@link IngredientCategory} enum.
     */
    public static IngredientCategory validateCategory(String category) {
        try {
            return IngredientCategory.valueOf(category.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ingredient category: " + category);
        }
    }

}
