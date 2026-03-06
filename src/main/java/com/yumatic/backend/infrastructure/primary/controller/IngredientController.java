package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.service.IngredientService;
import com.yumatic.backend.infrastructure.mapper.IngredientMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import static com.yumatic.backend.infrastructure.mapper.IngredientMapper.toDto;
import static com.yumatic.backend.infrastructure.mapper.IngredientMapper.validateCategory;

@RestController
@RequestMapping("/ingredients")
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
                    .map(IngredientMapper::toDto)
                    .toList();
        }

        // If no parameter is provided.
        return ingredientService.findAll()
                .stream()
                .map(IngredientMapper::toDto)
                .toList();
    }

}
