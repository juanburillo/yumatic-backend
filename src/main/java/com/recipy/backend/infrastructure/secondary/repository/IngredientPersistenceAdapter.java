package com.recipy.backend.infrastructure.secondary.repository;

import com.recipy.backend.domain.enums.IngredientCategory;
import com.recipy.backend.domain.model.Ingredient;
import com.recipy.backend.domain.repository.IngredientRepository;
import com.recipy.backend.infrastructure.secondary.entity.IngredientEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Persistence adapter for managing Ingredient entities.
 * This class implements the IngredientRepository interface
 * and uses JPA to interact with the database.
 */
@Repository
public class IngredientPersistenceAdapter implements IngredientRepository {

    private final JpaIngredientRepository jpaIngredientRepository;

    public IngredientPersistenceAdapter(final JpaIngredientRepository jpaIngredientRepository) {
        this.jpaIngredientRepository = jpaIngredientRepository;
    }

    /**
     * Retrieves all ingredients from the database.
     *
     * @return A list of Ingredient domain models.
     */
    @Override
    public List<Ingredient> findAll() {
        return jpaIngredientRepository.findAll()
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves ingredients by their category.
     *
     * @param category The category of ingredients to fetch.
     * @return A list of Ingredient domain models belonging to the specified category.
     */
    @Override
    public List<Ingredient> findByCategory(IngredientCategory category) {
        return jpaIngredientRepository.findByCategory(category)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    /**
     * Finds an ingredient by its name.
     *
     * @param name The name of the ingredient to find.
     * @return An Optional containing the found Ingredient domain model, or empty if not found.
     */
    @Override
    public Optional<Ingredient> findByName(String name) {
        // Finds the ingredient by name and converts it to a domain model if present.
        return jpaIngredientRepository.findByName(name).map(this::toDomain);
    }

    /**
     * Converts an IngredientEntity to an Ingredient domain model.
     *
     * @param entity The IngredientEntity to convert.
     * @return The corresponding Ingredient domain model.
     */
    private Ingredient toDomain(IngredientEntity entity) {
        return Ingredient.builder()
                .name(entity.getName())
                .category(entity.getCategory())
                .iconUrl(entity.getIconUrl())
                .build();
    }

}
