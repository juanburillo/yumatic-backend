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

@RestController
@RequestMapping("/api/v1/ingredients")
public class IngredientController {

    private final IngredientService ingredientService;

    public IngredientController(final IngredientService ingredientService) {
        this.ingredientService = ingredientService;
    }

    @GetMapping
    public List<IngredientResponse> findAll() {
        return ingredientService.findAll()
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/category")
    public List<IngredientResponse> findByCategory(@RequestParam(name = "category") IngredientCategory category) {
        return ingredientService.findByCategory(category)
                .stream()
                .map(this::toDto)
                .collect(Collectors.toList());
    }

    @GetMapping("/name")
    public IngredientResponse findByName(@RequestParam(name = "name") String name) {
        return toDto(ingredientService.findByName(name));
    }

    private IngredientResponse toDto(Ingredient domain) {
        return IngredientResponse.builder()
                .name(domain.getName())
                .category(domain.getCategory())
                .iconUrl(domain.getIconUrl())
                .build();
    }

}
