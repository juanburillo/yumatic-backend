package com.recipy.backend.infrastructure.primary.controller;

import com.recipy.backend.domain.enums.IngredientCategory;
import com.recipy.backend.domain.model.Ingredient;
import com.recipy.backend.domain.service.IngredientService;
import com.recipy.backend.infrastructure.primary.dto.IngredientResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * REST controller for managing ingredients.
 * This class provides endpoints to retrieve ingredient information,
 * including all ingredients, ingredients by category, and a specific ingredient by name.
 */
@RestController
@RequestMapping("/api/v1/ingredients")
@Tag(name = "Ingredients", description = "Endpoints for managing ingredients")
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
    @Operation(
            summary = "Get all ingredients",
            description = "Retrieves a list of all available ingredients.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successfully retrieved all ingredients",
                            content = @Content(array = @ArraySchema(schema = @Schema(implementation = IngredientResponse.class)))
                    )
            }
    )
    @GetMapping
    @CrossOrigin(origins = "http://localhost:5173")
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
    @Operation(
            summary = "Get ingredients by category",
            description = "Retrieves a list of ingredients based on a specified category.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successfully retrieved ingredients by category",
                            content = @Content(array = @ArraySchema(schema = @Schema(implementation = IngredientResponse.class)))
                    ),
                    @ApiResponse(
                            responseCode = "400",
                            description = "Invalid ingredient category",
                            content = @Content
                    )
            }
    )
    @GetMapping("/category")
    @CrossOrigin(origins = "http://localhost:5173")
    public List<IngredientResponse> findByCategory(@RequestParam(name = "category") String category) {
        IngredientCategory validCategory = validateCategory(category);
        return ingredientService.findByCategory(validCategory)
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
    @Operation(
            summary = "Get ingredient by name",
            description = "Retrieves a specific ingredient based on its name.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "Successfully retrieved ingredient by name",
                            content = @Content(schema = @Schema(implementation = IngredientResponse.class))
                    ),
                    @ApiResponse(
                            responseCode = "404",
                            description = "Ingredient not found",
                            content = @Content
                    )
            }
    )
    @GetMapping("/name")
    @CrossOrigin(origins = "http://localhost:5173")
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

    /**
     * Validates the provided category string by converting it to an IngredientCategory enum.
     *
     * @param category The category string to validate.
     * @return The corresponding IngredientCategory enum if valid.
     * @throws ResponseStatusException if the category string does not match any valid IngredientCategory.
     */
    private IngredientCategory validateCategory(String category) {
        try {
            return IngredientCategory.valueOf(category.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Ingredient category '" + category + "' is not valid.");
        }
    }

}
