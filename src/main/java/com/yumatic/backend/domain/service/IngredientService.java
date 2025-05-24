package com.yumatic.backend.domain.service;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.model.Ingredient;

import java.util.List;

public interface IngredientService {

    List<Ingredient> findAll();

    List<Ingredient> findByCategory(IngredientCategory category); // TODO delete.

    Ingredient findByName(String name); // TODO delete.

}
