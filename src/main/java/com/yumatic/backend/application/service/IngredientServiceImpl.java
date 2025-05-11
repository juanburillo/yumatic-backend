package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.exception.IngredientNotFoundException;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.repository.IngredientRepository;
import com.yumatic.backend.domain.service.IngredientService;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Implementation of the IngredientService interface. This service handles the business logic
 * related to ingredient management and interacts with the IngredientRepository for data access.
 */
@Service
public class IngredientServiceImpl implements IngredientService {

    private final IngredientRepository ingredientRepository;

    public IngredientServiceImpl(final IngredientRepository ingredientRepository) {
        this.ingredientRepository = ingredientRepository;
    }

    /**
     * Retrieves all ingredients from the database.
     *
     * @return A list of all Ingredient objects.
     */
    @Override
    public List<Ingredient> findAll() {
        return ingredientRepository.findAll();
    }

    /**
     * Retrieves all ingredients belonging to a specific category.
     *
     * @param category The IngredientCategory to filter ingredients by.
     * @return A list of Ingredient objects in the specified category.
     */
    @Override
    public List<Ingredient> findByCategory(IngredientCategory category) {
        return ingredientRepository.findByCategory(category);
    }

    /**
     * Finds an ingredient by its name. If the ingredient is not found, throws an IngredientNotFoundException.
     *
     * @param name The name of the ingredient to retrieve.
     * @return The Ingredient object corresponding to the specified name.
     * @throws IngredientNotFoundException if no ingredient is found for the given name.
     */
    @Override
    public Ingredient findByName(String name) {
        // If the ingredient is not found, throws an IngredientNotFoundException.
        return ingredientRepository.findByName(name).orElseThrow(() -> new IngredientNotFoundException("Ingredient with name '" + name + "' not found."));
    }

}
