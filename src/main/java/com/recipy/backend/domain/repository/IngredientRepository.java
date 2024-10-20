package com.recipy.backend.domain.repository;

import com.recipy.backend.domain.enums.IngredientCategory;
import com.recipy.backend.domain.model.Ingredient;

import java.util.List;
import java.util.Optional;

public interface IngredientRepository {

    List<Ingredient> findAll();

    List<Ingredient> findByCategory(IngredientCategory category);

    Optional<Ingredient> findByName(String name);

}
