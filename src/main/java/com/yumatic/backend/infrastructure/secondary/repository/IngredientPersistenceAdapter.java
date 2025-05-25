package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.repository.IngredientRepository;
import com.yumatic.backend.infrastructure.secondary.entity.IngredientEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class IngredientPersistenceAdapter implements IngredientRepository {

    private final JpaIngredientRepository jpaRepository;

    @Override
    public List<Ingredient> findAll() {
        return jpaRepository.findAll()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public List<Ingredient> findByCategory(IngredientCategory category) {
        return jpaRepository.findByCategory(category)
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Ingredient> findByName(String name) {
        return jpaRepository.findByName(name).map(this::toDomain);
    }

    private Ingredient toDomain(IngredientEntity entity) {
        return Ingredient.builder()
                .name(entity.getName())
                .category(entity.getCategory())
                .build();
    }

}
