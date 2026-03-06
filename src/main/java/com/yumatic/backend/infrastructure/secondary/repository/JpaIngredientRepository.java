package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.infrastructure.secondary.entity.IngredientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaIngredientRepository extends JpaRepository<IngredientEntity, Long> {

}
