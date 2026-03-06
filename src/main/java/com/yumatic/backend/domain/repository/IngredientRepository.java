package com.yumatic.backend.domain.repository;

import com.yumatic.backend.domain.model.Ingredient;

import java.util.List;

public interface IngredientRepository {

    List<Ingredient> findAll();

}
