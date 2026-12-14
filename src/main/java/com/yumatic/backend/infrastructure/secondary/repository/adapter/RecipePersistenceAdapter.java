package com.yumatic.backend.infrastructure.secondary.repository.adapter;

import com.yumatic.backend.domain.enums.IndexStatus;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.repository.RecipeRepository;
import com.yumatic.backend.infrastructure.mapper.RecipeMapper;
import com.yumatic.backend.infrastructure.secondary.repository.JpaRecipeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static com.yumatic.backend.infrastructure.mapper.RecipeMapper.toDomain;
import static com.yumatic.backend.infrastructure.mapper.RecipeMapper.toEntity;

@Repository
@RequiredArgsConstructor
public class RecipePersistenceAdapter implements RecipeRepository {

    private final JpaRecipeRepository jpaRepository;

    @Override
    public Optional<Recipe> findByIdAndUserId(UUID id, UUID userId) {
        return jpaRepository.findByIdAndUserId(id, userId).map(RecipeMapper::toDomain);
    }

    @Override
    public List<Recipe> findByUserId(UUID userId) {
        return jpaRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(RecipeMapper::toDomain)
                .toList();
    }

    @Override
    public List<Recipe> findByUserId(UUID userId, int size) {
        return jpaRepository.findByUserId(userId, PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "createdAt")))
                .stream()
                .map(RecipeMapper::toDomain)
                .toList();
    }

    @Override
    public Recipe save(Recipe recipe) {
        return toDomain(jpaRepository.save(toEntity(recipe)));
    }

    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public int countByUserId(UUID userId) {
        return jpaRepository.countByUserId(userId);
    }

    @Override
    public Optional<Recipe> findByShareId(String shareId) {
        return jpaRepository.findByShareId(shareId).map(RecipeMapper::toDomain);
    }

    @Override
    public boolean existsByShareId(String shareId) {
        return jpaRepository.existsByShareId(shareId);
    }

    @Override
    public List<Recipe> findIndexable() {
        return jpaRepository.findByIndexStatusAndShareIdIsNotNullOrderByIndexReviewedAtDesc(IndexStatus.APPROVED)
                .stream()
                .map(RecipeMapper::toDomain)
                .toList();
    }

}
