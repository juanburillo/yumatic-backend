package com.yumatic.backend.infrastructure.secondary.repository.adapter;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.model.Recipe;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.infrastructure.secondary.entity.RecipeEntity;
import com.yumatic.backend.infrastructure.secondary.entity.UserEntity;
import com.yumatic.backend.infrastructure.secondary.repository.JpaRecipeRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RecipePersistenceAdapter")
class RecipePersistenceAdapterTest {

    @Mock
    private JpaRecipeRepository jpaRepository;

    @InjectMocks
    private RecipePersistenceAdapter underTest;

    private RecipeEntity buildValidRecipeEntity() {
        return new RecipeEntity(
                UUID.randomUUID(),
                new UserEntity(UUID.randomUUID(), "test@example.com", "Test User", "TestPassword123", (byte) 3, null, false, null),
                "Recipe",
                "Description",
                MealType.LUNCH,
                List.of(DietType.OMNIVORE),
                500,
                List.of("200g Chicken Breast, grilled"),
                "Preparation Guide",
                "Final Tips"
        );
    }

    @Nested
    @DisplayName("findById()")
    class FindByIdTests {
        @Test
        @DisplayName("Should return recipe with the given ID")
        void shouldReturnRecipeWithTheGivenId() {
            // Arrange
            RecipeEntity entity = buildValidRecipeEntity();
            UUID id = entity.getId();

            when(jpaRepository.findById(id)).thenReturn(Optional.of(entity));

            // Act
            Optional<Recipe> result = underTest.findById(id);

            // Assert
            verify(jpaRepository).findById(id);

            assertThat(result).isPresent();
            assertThat(result.get().getId()).isEqualTo(id);
            assertThat(result.get().getUser().getId()).isEqualTo(entity.getUser().getId());
        }

        @Test
        @DisplayName("Should return empty optional when recipe is not found")
        void shouldReturnEmptyOptionalWhenRecipeIsNotFound() {
            // Arrange
            UUID nonExistentId = UUID.randomUUID();

            when(jpaRepository.findById(nonExistentId)).thenReturn(Optional.empty());

            // Act
            Optional<Recipe> result = underTest.findById(nonExistentId);

            // Assert
            verify(jpaRepository).findById(nonExistentId);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findByUserId()")
    class FindByUserIdTests {
        @Test
        @DisplayName("Should return all recipes for user ID")
        void shouldReturnAllRecipesForUserId() {
            // Arrange
            RecipeEntity entity = buildValidRecipeEntity();
            UUID userId = entity.getUser().getId();

            List<RecipeEntity> entities = List.of(entity);

            when(jpaRepository.findByUserId(userId)).thenReturn(entities);

            // Act
            List<Recipe> result = underTest.findByUserId(userId);

            // Assert
            verify(jpaRepository).findByUserId(userId);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getUser().getId()).isEqualTo(userId);
        }

        @Test
        @DisplayName("Should return empty list when user has no recipes")
        void shouldReturnEmptyListWhenUserHasNoRecipes() {
            // Arrange
            UUID userId = UUID.randomUUID();

            when(jpaRepository.findByUserId(userId)).thenReturn(List.of());

            // Act
            List<Recipe> result = underTest.findByUserId(userId);

            // Assert
            verify(jpaRepository).findByUserId(userId);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findByUserId() with size")
    class FindByUserIdWithSizeTests {
        @Test
        @DisplayName("Should return recipes limited by size")
        void shouldReturnRecipesLimitedBySize() {
            // Arrange
            RecipeEntity entity = buildValidRecipeEntity();
            UUID userId = entity.getUser().getId();
            int size = 10;

            when(jpaRepository.findByUserId(userId, Pageable.ofSize(size))).thenReturn(List.of(entity));

            // Act
            List<Recipe> result = underTest.findByUserId(userId, size);

            // Assert
            verify(jpaRepository).findByUserId(userId, Pageable.ofSize(size));

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getUser().getId()).isEqualTo(userId);
        }

        @Test
        @DisplayName("Should return empty list when user has no recipes")
        void shouldReturnEmptyListWhenUserHasNoRecipes() {
            // Arrange
            UUID userId = UUID.randomUUID();
            int size = 10;

            when(jpaRepository.findByUserId(userId, Pageable.ofSize(size))).thenReturn(List.of());

            // Act
            List<Recipe> result = underTest.findByUserId(userId, size);

            // Assert
            verify(jpaRepository).findByUserId(userId, Pageable.ofSize(size));

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("save()")
    class SaveTests {
        @Test
        @DisplayName("Should save recipe and return mapped domain model")
        void shouldSaveRecipeAndReturnMappedDomainModel() {
            // Arrange
            RecipeEntity entity = buildValidRecipeEntity();
            UUID id = entity.getId();

            User user = new User(UUID.randomUUID(), "test@example.com", "Test User", "TestPassword123", (byte) 3, null, false, null);
            Recipe recipe = new Recipe(
                    id, user,
                    "Recipe", "Description",
                    MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    List.of("200g Chicken Breast, grilled"),
                    "Preparation Guide", "Final Tips"
            );

            when(jpaRepository.save(any(RecipeEntity.class))).thenReturn(entity);

            // Act
            Recipe result = underTest.save(recipe);

            // Assert
            verify(jpaRepository).save(any(RecipeEntity.class));

            assertThat(result)
                    .extracting(Recipe::getId, Recipe::getMealType, Recipe::getDietTypes)
                    .containsExactly(id, MealType.LUNCH, List.of(DietType.OMNIVORE));
        }
    }

    @Nested
    @DisplayName("deleteById()")
    class DeleteByIdTests {
        @Test
        @DisplayName("Should delete recipe by ID")
        void shouldDeleteRecipeById() {
            // Arrange
            UUID id = UUID.randomUUID();

            // Act
            underTest.deleteById(id);

            // Assert
            verify(jpaRepository).deleteById(id);
        }
    }

    @Nested
    @DisplayName("countByUserId()")
    class CountByUserIdTests {
        @Test
        @DisplayName("Should return the number of recipes for the given user ID")
        void shouldReturnNumberOfRecipesForUserId() {
            // Arrange
            UUID userId = UUID.randomUUID();

            when(jpaRepository.countByUserId(userId)).thenReturn(5);

            // Act
            int result = underTest.countByUserId(userId);

            // Assert
            verify(jpaRepository).countByUserId(userId);

            assertThat(result).isEqualTo(5);
        }

        @Test
        @DisplayName("Should return zero when user has no recipes")
        void shouldReturnZeroWhenUserHasNoRecipes() {
            // Arrange
            UUID userId = UUID.randomUUID();

            when(jpaRepository.countByUserId(userId)).thenReturn(0);

            // Act
            int result = underTest.countByUserId(userId);

            // Assert
            verify(jpaRepository).countByUserId(userId);

            assertThat(result).isZero();
        }
    }

}
