package com.yumatic.backend.domain.service;

import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.model.GeneratedRecipe;
import com.yumatic.backend.domain.model.Recipe;

import java.util.List;
import java.util.UUID;

public interface RecipeService {

    GeneratedRecipe generate(Recipe recipe, Language lang);

    Recipe findById(UUID id);

    List<Recipe> findAll();

    /**
     * Saves the recipe for the authenticated user; a valid {@code signature} from generation marks it as verified.
     */
    Recipe save(Recipe recipe, String signature);

    void deleteById(UUID id);

    int count();

    /**
     * Makes one of the authenticated user's recipes public and returns it with its share id.
     */
    Recipe share(UUID id);

    void unshare(UUID id);

    Recipe findShared(String shareId);

    List<Recipe> findIndexable();

}
