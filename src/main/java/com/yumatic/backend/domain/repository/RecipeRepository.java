package com.yumatic.backend.domain.repository;

import com.yumatic.backend.domain.model.Recipe;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecipeRepository {

    Optional<Recipe> findById(UUID id);

    List<Recipe> findByUserId(UUID userId);

    Recipe save(Recipe recipe);

    Optional<Recipe> deleteById(UUID id);

}
