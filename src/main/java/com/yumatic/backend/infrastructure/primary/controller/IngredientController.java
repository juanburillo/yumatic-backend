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

import java.util.List;

@RestController
@RequestMapping("/api/v1/ingredients")
@RequiredArgsConstructor
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping
    public List<IngredientResponse> findAll() {
        return ingredientService.findAll()
                .stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/category")
    public List<IngredientResponse> findByCategory(@RequestParam String category) {
        IngredientCategory validCategory = validateCategory(category);
        return ingredientService.findByCategory(validCategory)
                .stream()
                .map(this::toDto)
                .toList();
    }

    @GetMapping("/name")
    public IngredientResponse findByName(@RequestParam String name) {
        return toDto(ingredientService.findByName(name));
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
