package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.repository.IngredientRepository;
import com.yumatic.backend.infrastructure.secondary.entity.IngredientEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Persistence adapter for managing {@link IngredientEntity}.
 * <p>
 * This class implements the {@link IngredientRepository} interface
 * and uses JPA to interact with the database.
 */
@Repository
@RequiredArgsConstructor
public class IngredientPersistenceAdapter implements IngredientRepository {

    private final JpaIngredientRepository repository;

    /**
     * Retrieves all ingredients from the database.
     *
     * @return a list of {@link Ingredient} domain models.
     */
    @Override
    public List<Ingredient> findAll() {
        return repository.findAll()
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    /**
     * Retrieves ingredients by their category.
     *
     * @param category the category of ingredients to fetch.
     * @return a list of {@link Ingredient} domain models belonging to the specified category.
     */
    @Override
    public List<Ingredient> findByCategory(IngredientCategory category) {
        return repository.findByCategory(category)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    /**
     * Finds an ingredient by its name.
     *
     * @param name the name of the ingredient to find.
     * @return an {@link Optional} containing the found {@link Ingredient} domain model, or empty if not found.
     */
    @Override
    public Optional<Ingredient> findByName(String name) {
        // Finds the ingredient by name and converts it to a domain model if present.
        return repository.findByName(name).map(this::toDomain);
    }

    /**
     * Converts an {@link IngredientEntity} to an {@link Ingredient} domain model.
     *
     * @param entity the {@link IngredientEntity} to convert.
     * @return the corresponding {@link Ingredient} domain model.
     */
    private Ingredient toDomain(IngredientEntity entity) {
        return Ingredient.builder()
                .name(entity.getName())
                .category(entity.getCategory())
                .build();
    }

}
