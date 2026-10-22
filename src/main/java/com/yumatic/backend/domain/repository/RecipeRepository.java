package com.yumatic.backend.domain.repository;

import com.yumatic.backend.domain.model.Recipe;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RecipeRepository {

    Optional<Recipe> findByIdAndUserId(UUID id, UUID userId);

    List<Recipe> findByUserId(UUID userId);

    List<Recipe> findByUserId(UUID userId, int size);

    Recipe save(Recipe recipe);

    void deleteById(UUID id);

    int countByUserId(UUID userId);

    Optional<Recipe> findByShareId(String shareId);

    boolean existsByShareId(String shareId);

    List<Recipe> findIndexable();

}
