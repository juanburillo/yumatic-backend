package com.recipy.backend.domain.service;

import com.recipy.backend.domain.enums.IngredientCategory;
import com.recipy.backend.domain.model.Ingredient;

import java.util.List;
import java.util.Optional;

public interface IngredientService {

    List<Ingredient> findAll();

    List<Ingredient> findByCategory(IngredientCategory category);

    Optional<Ingredient> findByName(String name);

}
