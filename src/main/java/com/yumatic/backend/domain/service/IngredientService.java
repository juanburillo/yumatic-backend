package com.yumatic.backend.domain.service;

import com.yumatic.backend.domain.model.Ingredient;

import java.util.List;

public interface IngredientService {

    List<Ingredient> findAll();

}
