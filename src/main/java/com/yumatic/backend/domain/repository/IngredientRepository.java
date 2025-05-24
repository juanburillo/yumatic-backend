package com.yumatic.backend.domain.repository;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.model.Ingredient;

import java.util.List;
import java.util.Optional;

public interface IngredientRepository {

    List<Ingredient> findAll();

    List<Ingredient> findByCategory(IngredientCategory category); // TODO delete.

    Optional<Ingredient> findByName(String name); // TODO delete.

}
