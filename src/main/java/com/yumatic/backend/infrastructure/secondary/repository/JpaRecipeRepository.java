package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.domain.enums.IndexStatus;
import com.yumatic.backend.infrastructure.secondary.entity.RecipeEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface JpaRecipeRepository extends JpaRepository<RecipeEntity, UUID> {

    Optional<RecipeEntity> findByIdAndUserId(UUID id, UUID userId);

    List<RecipeEntity> findByUserIdOrderByCreatedAtDesc(UUID userId);

    List<RecipeEntity> findByUserId(UUID userId, Pageable pageable);

    int countByUserId(UUID userId);

    Optional<RecipeEntity> findByShareId(String shareId);

    boolean existsByShareId(String shareId);

    List<RecipeEntity> findByIndexStatusAndShareIdIsNotNullOrderByIndexReviewedAtDesc(IndexStatus indexStatus);

}
