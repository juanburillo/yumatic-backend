package com.yumatic.backend.infrastructure.secondary.repository.adapter;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.IndexStatus;
import com.yumatic.backend.domain.enums.Language;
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
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.time.Instant;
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
                new UserEntity(UUID.randomUUID(), "test@example.com", "Test User", "TestPassword123", (byte) 3, null, false, null, null, null),
                "Recipe",
                "Description",
                MealType.LUNCH,
                List.of(DietType.OMNIVORE),
                500,
                List.of("200g Chicken Breast, grilled"),
                "Preparation Guide",
                "Final Tips",
                null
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
            UUID userId = entity.getUser().getId();

            when(jpaRepository.findByIdAndUserId(id, userId)).thenReturn(Optional.of(entity));

            // Act
            Optional<Recipe> result = underTest.findByIdAndUserId(id, userId);

            // Assert
            verify(jpaRepository).findByIdAndUserId(id, userId);

            assertThat(result).isPresent();
            assertThat(result.get().getId()).isEqualTo(id);
            assertThat(result.get().getUser().getId()).isEqualTo(entity.getUser().getId());
        }

        @Test
        @DisplayName("Should return empty optional when recipe is not found")
        void shouldReturnEmptyOptionalWhenRecipeIsNotFound() {
            // Arrange
            UUID nonExistentId = UUID.randomUUID();
            UUID userId = UUID.randomUUID();

            when(jpaRepository.findByIdAndUserId(nonExistentId, userId)).thenReturn(Optional.empty());

            // Act
            Optional<Recipe> result = underTest.findByIdAndUserId(nonExistentId, userId);

            // Assert
            verify(jpaRepository).findByIdAndUserId(nonExistentId, userId);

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

            when(jpaRepository.findByUserIdOrderByCreatedAtDesc(userId)).thenReturn(entities);

            // Act
            List<Recipe> result = underTest.findByUserId(userId);

            // Assert
            verify(jpaRepository).findByUserIdOrderByCreatedAtDesc(userId);

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getUser().getId()).isEqualTo(userId);
        }

        @Test
        @DisplayName("Should return empty list when user has no recipes")
        void shouldReturnEmptyListWhenUserHasNoRecipes() {
            // Arrange
            UUID userId = UUID.randomUUID();

            when(jpaRepository.findByUserIdOrderByCreatedAtDesc(userId)).thenReturn(List.of());

            // Act
            List<Recipe> result = underTest.findByUserId(userId);

            // Assert
            verify(jpaRepository).findByUserIdOrderByCreatedAtDesc(userId);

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

            when(jpaRepository.findByUserId(userId, PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "createdAt")))).thenReturn(List.of(entity));

            // Act
            List<Recipe> result = underTest.findByUserId(userId, size);

            // Assert
            verify(jpaRepository).findByUserId(userId, PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "createdAt")));

            assertThat(result).hasSize(1);
            assertThat(result.get(0).getUser().getId()).isEqualTo(userId);
        }

        @Test
        @DisplayName("Should return empty list when user has no recipes")
        void shouldReturnEmptyListWhenUserHasNoRecipes() {
            // Arrange
            UUID userId = UUID.randomUUID();
            int size = 10;

            when(jpaRepository.findByUserId(userId, PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "createdAt")))).thenReturn(List.of());

            // Act
            List<Recipe> result = underTest.findByUserId(userId, size);

            // Assert
            verify(jpaRepository).findByUserId(userId, PageRequest.of(0, size, Sort.by(Sort.Direction.DESC, "createdAt")));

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

            User user = new User(UUID.randomUUID(), "test@example.com", "Test User", "TestPassword123", (byte) 3, null, false, null, null, null);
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

    @Nested
    @DisplayName("sharing")
    class SharingTests {
        @Test
        @DisplayName("Should map sharing fields when finding by share id")
        void shouldMapSharingFieldsWhenFindingByShareId() {
            // Arrange
            RecipeEntity entity = buildValidRecipeEntity();
            entity.setLanguage(Language.SPANISH);
            entity.setServings(2);
            entity.setVerified(true);
            entity.setShareId("abc123def4");
            entity.setSharedAt(Instant.parse("2026-10-01T10:00:00Z"));
            entity.setIndexStatus(IndexStatus.PENDING);
            when(jpaRepository.findByShareId("abc123def4")).thenReturn(Optional.of(entity));

            // Act
            Optional<Recipe> result = underTest.findByShareId("abc123def4");

            // Assert
            assertThat(result).get()
                    .extracting(Recipe::getShareId, Recipe::getLanguage, Recipe::getServings, Recipe::isVerified,
                            Recipe::getIndexStatus)
                    .containsExactly("abc123def4", Language.SPANISH, 2, true, IndexStatus.PENDING);
        }

        @Test
        @DisplayName("Should keep sharing fields when saving")
        void shouldKeepSharingFieldsWhenSaving() {
            // Arrange
            Recipe recipe = new Recipe(
                    UUID.randomUUID(),
                    new User(UUID.randomUUID(), "test@example.com", "Test User", "TestPassword123", (byte) 3, null, false, null, null, null),
                    "Recipe", "Description", MealType.LUNCH, List.of(DietType.OMNIVORE), 500,
                    List.of("200g Chicken Breast, grilled"), "Preparation Guide", "Final Tips"
            );
            recipe.setVerified(true);
            recipe.setShareId("abc123def4");
            recipe.setIndexStatus(IndexStatus.APPROVED);
            when(jpaRepository.save(any(RecipeEntity.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // Act
            Recipe result = underTest.save(recipe);

            // Assert
            assertThat(result)
                    .extracting(Recipe::getShareId, Recipe::isVerified, Recipe::getIndexStatus)
                    .containsExactly("abc123def4", true, IndexStatus.APPROVED);
        }

        @Test
        @DisplayName("Should list approved shared recipes")
        void shouldListApprovedSharedRecipes() {
            // Arrange
            RecipeEntity entity = buildValidRecipeEntity();
            entity.setShareId("abc123def4");
            entity.setIndexStatus(IndexStatus.APPROVED);
            when(jpaRepository.findByIndexStatusAndShareIdIsNotNullOrderByIndexReviewedAtDesc(IndexStatus.APPROVED))
                    .thenReturn(List.of(entity));

            // Act & Assert
            assertThat(underTest.findIndexable()).singleElement()
                    .extracting(Recipe::getShareId)
                    .isEqualTo("abc123def4");
        }
    }
}
