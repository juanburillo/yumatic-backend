package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.infrastructure.secondary.entity.RecipeEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface JpaRecipeRepository extends JpaRepository<RecipeEntity, UUID> {

    List<RecipeEntity> findByUserIdOrderByCreatedAtDesc(UUID userId);

    List<RecipeEntity> findByUserId(UUID userId, Pageable pageable);

    int countByUserId(UUID userId);

}
