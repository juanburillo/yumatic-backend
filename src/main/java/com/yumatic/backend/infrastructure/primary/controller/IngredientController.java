package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.service.IngredientService;
import com.yumatic.backend.infrastructure.primary.dto.IngredientResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/v1/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping
    public Object findIngredients(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category
    ) {
        // If name parameter is provided.
        if (name != null) {
            return toDto(ingredientService.findByName(name));
        }

        // If category parameter is provided.
        if (category != null) {
            IngredientCategory validCategory = validateCategory(category);
            return ingredientService.findByCategory(validCategory)
                    .stream()
                    .map(this::toDto)
                    .toList();
        }

        // If no parameter is provided.
        return ingredientService.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    private IngredientResponse toDto(Ingredient domain) {
        return IngredientResponse.builder()
                .name(domain.getName())
                .category(domain.getCategory())
                .build();
    }

    /**
     * Validates the provided {@code category} string by converting it to an {@link IngredientCategory} enum.
     */
    private IngredientCategory validateCategory(String category) {
        try {
            return IngredientCategory.valueOf(category.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid ingredient category: " + category);
        }
    }

}
