package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.service.RecipeService;
import com.yumatic.backend.infrastructure.mapper.RecipeMapper;
import com.yumatic.backend.infrastructure.primary.dto.GenerateRecipeRequest;
import com.yumatic.backend.infrastructure.primary.dto.GenerateRecipeResponse;
import com.yumatic.backend.infrastructure.primary.dto.SaveRecipeRequest;
import com.yumatic.backend.infrastructure.primary.dto.SaveRecipeResponse;
import com.yumatic.backend.infrastructure.primary.validation.ValidationSequences;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

import static com.yumatic.backend.infrastructure.mapper.RecipeMapper.*;

@RestController
@RequestMapping("/recipes")
@RequiredArgsConstructor
public class RecipeController {

    private final RecipeService recipeService; // Persistence.

    @PostMapping("/generate")
    public GenerateRecipeResponse generate(
            @Validated(ValidationSequences.Complete.class) @RequestBody GenerateRecipeRequest request,
            @RequestParam(required = true) String lang
    ) {
        validateLanguage(lang);
        return toGenerateResponseDto(recipeService.generate(toDomain(request), Language.valueOf(lang)));
    }

    @GetMapping
    public Object findRecipes(
            @RequestParam(required = false) UUID id,
            @RequestParam(required = false) UUID userId
    ) {
        // If id parameter is provided.
        if (id != null) {
            return toGetDto(recipeService.findById(id));
        }

        // If userId parameter is provided.
        if (userId != null) {
            return recipeService.findByUserId(userId)
                    .stream()
                    .map(RecipeMapper::toGetDto)
                    .toList();
        }

        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A parameter must be specified");
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public SaveRecipeResponse save(
            @Validated(ValidationSequences.Complete.class) @RequestBody SaveRecipeRequest recipe
    ) {
        return toSaveDto(recipeService.save(toDomain(recipe)));
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteById(@RequestParam UUID id) {
        recipeService.deleteById(id);
    }

    /**
     * Validates the provided {@code lang} string by checking if it matches any {@link Language} enum.
     */
    private void validateLanguage(String lang) {
        try {
            Language.valueOf(lang.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid language: " + lang);
        }
    }

}
