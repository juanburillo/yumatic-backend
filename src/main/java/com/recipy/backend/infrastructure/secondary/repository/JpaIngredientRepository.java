package com.recipy.backend.infrastructure.secondary.repository;

import com.recipy.backend.domain.enums.IngredientCategory;
import com.recipy.backend.infrastructure.secondary.entity.IngredientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JpaIngredientRepository extends JpaRepository<IngredientEntity, Long> {

    List<IngredientEntity> findByCategory(IngredientCategory category);

    Optional<IngredientEntity> findByName(String name);

}
