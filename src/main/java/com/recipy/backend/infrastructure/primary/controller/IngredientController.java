package com.recipy.backend.infrastructure.primary.controller;

import com.recipy.backend.domain.enums.IngredientCategory;
import com.recipy.backend.domain.model.Ingredient;
import com.recipy.backend.domain.service.IngredientService;
import com.recipy.backend.infrastructure.primary.dto.IngredientResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for managing ingredients.
 * This class provides endpoints to retrieve ingredient information,
 * including all ingredients, ingredients by category, and a specific ingredient by name.
 */
@RestController
@RequestMapping("/api/v1/ingredients")
public class IngredientController {

    private final IngredientService ingredientService;

    public IngredientController(final IngredientService ingredientService) {
        this.ingredientService = ingredientService;
    }

    /**
     * Retrieves a list of all ingredients.
     *
     * @return A list of IngredientResponse objects representing all ingredients.
     */
    @GetMapping
    public List<IngredientResponse> findAll() {
        return ingredientService.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a list of ingredients filtered by category.
     *
     * @param category The category of ingredients to filter by.
     * @return A list of IngredientResponse objects for the specified category.
     */
    @GetMapping("/category")
    public List<IngredientResponse> findByCategory(@RequestParam(name = "category") IngredientCategory category) {
        return ingredientService.findByCategory(category)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves a specific ingredient by its name.
     *
     * @param name The name of the ingredient to retrieve.
     * @return An IngredientResponse object representing the specified ingredient.
     */
    @GetMapping("/name")
    public IngredientResponse findByName(@RequestParam(name = "name") String name) {
        return toDto(ingredientService.findByName(name));
    }

    /**
     * Converts a domain Ingredient object to an IngredientResponse DTO.
     *
     * @param domain The Ingredient domain object to convert.
     * @return The corresponding IngredientResponse DTO.
     */
    private IngredientResponse toDto(Ingredient domain) {
        return IngredientResponse.builder()
                .name(domain.getName())
                .category(domain.getCategory())
                .iconUrl(domain.getIconUrl())
                .build();
    }

}
