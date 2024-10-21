package com.recipy.backend.infrastructure.secondary.repository;

import com.recipy.backend.domain.enums.IngredientCategory;
import com.recipy.backend.domain.model.Ingredient;
import com.recipy.backend.domain.repository.IngredientRepository;
import com.recipy.backend.infrastructure.secondary.entity.IngredientEntity;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class IngredientPersistenceAdapter implements IngredientRepository {

    private final JpaIngredientRepository jpaIngredientRepository;

    public IngredientPersistenceAdapter(final JpaIngredientRepository jpaIngredientRepository) {
        this.jpaIngredientRepository = jpaIngredientRepository;
    }

    @Override
    public List<Ingredient> findAll() {
        return jpaIngredientRepository.findAll()
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public List<Ingredient> findByCategory(IngredientCategory category) {
        return jpaIngredientRepository.findByCategory(category)
                .stream()
                .map(this::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Ingredient> findByName(String name) {
        return jpaIngredientRepository.findByName(name).map(this::toDomain);
    }

    private Ingredient toDomain(IngredientEntity entity) {
        return Ingredient.builder()
                .name(entity.getName())
                .category(entity.getCategory())
                .iconUrl(entity.getIconUrl())
                .build();
    }

}
