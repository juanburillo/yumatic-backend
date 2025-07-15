package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.domain.repository.RecipeRepository;
import com.yumatic.backend.infrastructure.secondary.entity.IngredientEntity;
import com.yumatic.backend.infrastructure.secondary.entity.RecipeEntity;
import com.yumatic.backend.infrastructure.secondary.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RecipePersistenceAdapter implements RecipeRepository {

    private final JpaRecipeRepository jpaRepository;

    @Override
    public Optional<Recipe> findById(UUID id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<Recipe> findByUserId(UUID userId) {
        return jpaRepository.findByUserId(userId)
                .stream()
                .map(this::toDomain)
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

    private Recipe toDomain(RecipeEntity entity) {
        return new Recipe(
                entity.getId(),
                toDomain(entity.getUser()),
                entity.getTitle(),
                entity.getDescription(),
                entity.getMealType(),
                entity.getDietType(),
                entity.getCalories(),
                entity.getIngredients().stream().map(this::toDomain).toList(),
                entity.getPreparationGuide(),
                entity.getFinalTips()
        );
    }

    private RecipeEntity toEntity(Recipe domain) {
        return new RecipeEntity(
                domain.getId(),
                toEntity(domain.getUser()),
                domain.getTitle(),
                domain.getDescription(),
                domain.getMealType(),
                domain.getDietType(),
                domain.getCalories(),
                domain.getIngredients().stream().map(this::toEntity).toList(),
                domain.getPreparationGuide(),
                domain.getFinalTips()
        );
    }

    private User toDomain(UserEntity entity) {
        return new User(
                entity.getId(),
                entity.getEmail(),
                entity.getName(),
                entity.getPassword()
        );
    }

    private UserEntity toEntity(User domain) {
        return new UserEntity(
                domain.getId(),
                domain.getEmail(),
                domain.getName(),
                domain.getPassword()
        );
    }

    private Ingredient toDomain(IngredientEntity entity) {
        return new Ingredient(
                entity.getId(),
                entity.getName(),
                entity.getCategory()
        );
    }

    private IngredientEntity toEntity(Ingredient domain) {
        return new IngredientEntity(
                domain.getId(),
                domain.getName(),
                domain.getCategory()
        );
    }

}
