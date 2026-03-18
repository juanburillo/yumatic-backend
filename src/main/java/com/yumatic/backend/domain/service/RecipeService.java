package com.yumatic.backend.domain.service;

import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.model.Recipe;

import java.util.List;
import java.util.UUID;

public interface RecipeService {

    Recipe generate(Recipe recipe, Language lang);

    Recipe findById(UUID id);

    List<Recipe> findByUserId(UUID userId);

    Recipe save(Recipe recipe);

    void deleteById(UUID id);

    int countByUserId(UUID userId);

}
