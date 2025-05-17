package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.exception.IngredientNotFoundException;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.repository.IngredientRepository;
import com.yumatic.backend.domain.service.IngredientService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of the {@link IngredientService} interface.
 * <p>
 * This service handles the business logic related to ingredient management
 * and interacts with {@link IngredientRepository} for data access.
 */
@Service
@RequiredArgsConstructor
public class IngredientServiceImpl implements IngredientService {

    private final IngredientRepository ingredientRepository;

    /**
     * Retrieves all ingredients from the database.
     *
     * @return a list of all {@link Ingredient} objects.
     */
    @Override
    public List<Ingredient> findAll() {
        return ingredientRepository.findAll();
    }

    /**
     * Retrieves all ingredients belonging to a specific category.
     *
     * @param category the {@link IngredientCategory} to filter ingredients by.
     * @return a list of {@link Ingredient} objects in the specified category.
     */
    @Override
    public List<Ingredient> findByCategory(IngredientCategory category) {
        return ingredientRepository.findByCategory(category);
    }

    /**
     * Finds an ingredient by its name.
     *
     * @param name the name of the ingredient to retrieve.
     * @return the {@link Ingredient} object corresponding to the specified name.
     * @throws IngredientNotFoundException if no ingredient is found for the given name.
     */
    @Override
    public Ingredient findByName(String name) {
        // If the ingredient is not found, throws an IngredientNotFoundException.
        return ingredientRepository.findByName(name).orElseThrow(() -> new IngredientNotFoundException(name));
    }

}
