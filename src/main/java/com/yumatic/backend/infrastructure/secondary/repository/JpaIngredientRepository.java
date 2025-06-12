package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.infrastructure.secondary.entity.IngredientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface JpaIngredientRepository extends JpaRepository<IngredientEntity, String> {

    List<IngredientEntity> findByCategory(IngredientCategory category);

    Optional<IngredientEntity> findByName(String name);

}
