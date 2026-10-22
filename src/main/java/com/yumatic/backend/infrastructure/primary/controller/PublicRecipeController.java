package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.service.RecipeService;
import com.yumatic.backend.infrastructure.mapper.RecipeMapper;
import com.yumatic.backend.infrastructure.primary.dto.IndexedRecipeResponse;
import com.yumatic.backend.infrastructure.primary.dto.PublicRecipeResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import static com.yumatic.backend.infrastructure.mapper.RecipeMapper.toPublicDto;

/**
 * Shared recipes, readable without authentication.
 */
@RestController
@RequestMapping("/public/recipes")
@RequiredArgsConstructor
public class PublicRecipeController {

    private final RecipeService recipeService;

    @GetMapping("/{shareId}")
    public PublicRecipeResponse findShared(@PathVariable String shareId) {
        return toPublicDto(recipeService.findShared(shareId));
    }

    @GetMapping("/indexed")
    public List<IndexedRecipeResponse> findIndexable() {
        return recipeService.findIndexable()
                .stream()
                .map(RecipeMapper::toIndexedDto)
                .toList();
    }

}
