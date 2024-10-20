package com.recipy.backend.application.service;

import com.recipy.backend.domain.enums.IngredientCategory;
import com.recipy.backend.domain.exception.IngredientNotFoundException;
import com.recipy.backend.domain.model.Ingredient;
import com.recipy.backend.domain.repository.IngredientRepository;
import com.recipy.backend.domain.service.IngredientService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class IngredientServiceImpl implements IngredientService {

    private final IngredientRepository ingredientRepository;

    public IngredientServiceImpl(final IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    @Override
    public List<Ingredient> findAll() {
        return ingredientRepository.findAll();
    }

    @Override
    public List<Ingredient> findByCategory(IngredientCategory category) {
        return ingredientRepository.findByCategory(category);
    }

    @Override
    public Ingredient findByName(String name) {
        return ingredientRepository.findByName(name).orElseThrow(() -> new IngredientNotFoundException("Ingredient not found for name: " + name));
    }

}
