package com.yumatic.backend.infrastructure.secondary.repository;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.infrastructure.secondary.entity.IngredientEntity;
import com.yumatic.backend.infrastructure.secondary.repository.adapter.IngredientPersistenceAdapter;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("IngredientPersistenceAdapter")
class IngredientPersistenceAdapterTest {

    @Mock
    private JpaIngredientRepository jpaRepository;

    @InjectMocks
    private IngredientPersistenceAdapter underTest;

    @Nested
    @DisplayName("findAll()")
    class FindAllTests {
        @Test
        @DisplayName("Should return all ingredients")
        void shouldReturnAllIngredients() {
            // Arrange
            List<IngredientEntity> entities = List.of(
                    new IngredientEntity(1L, "Steak", IngredientCategory.MEATS),
                    new IngredientEntity(2L, "Rice", IngredientCategory.GRAINS)
            );

            when(jpaRepository.findAll()).thenReturn(entities);

            // Act
            List<Ingredient> result = underTest.findAll();

            // Assert
            verify(jpaRepository).findAll();

            assertThat(result)
                    .hasSize(2)
                    .extracting(
                            Ingredient::getId,
                            Ingredient::getName,
                            Ingredient::getCategory
                    )
                    .containsExactly(
                            tuple(1L, "Steak", IngredientCategory.MEATS),
                            tuple(2L, "Rice", IngredientCategory.GRAINS)
                    );
        }

        @Test
        @DisplayName("Should return empty list when repository is empty")
        void shouldReturnEmptyListWhenRepositoryIsEmpty() {
            // Arrange
            when(jpaRepository.findAll()).thenReturn(List.of());

            // Act
            List<Ingredient> result = underTest.findAll();

            // Assert
            verify(jpaRepository).findAll();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findByCategory()")
    class FindByCategoryTests {
        @Test
        @DisplayName("Should return ingredients for the given category")
        void shouldReturnIngredientsForTheGivenCategory() {
            // Arrange
            IngredientCategory category = IngredientCategory.MEATS;
            List<IngredientEntity> entities = List.of(
                    new IngredientEntity(1L, "Steak", category),
                    new IngredientEntity(2L, "Bacon", category)
            );

            when(jpaRepository.findByCategory(category)).thenReturn(entities);

            // Act
            List<Ingredient> result = underTest.findByCategory(category);

            // Assert
            verify(jpaRepository).findByCategory(category);

            assertThat(result)
                    .hasSize(2)
                    .allSatisfy(ingredient -> {
                        assertThat(ingredient.getCategory()).isEqualTo(category);
                    });
        }

        @Test
        @DisplayName("Should return empty list if no ingredients match category")
        void shouldReturnEmptyListIfNoIngredientsMatchCategory() {
            // Arrange
            IngredientCategory category = IngredientCategory.VEGETABLES;

            when(jpaRepository.findByCategory(category)).thenReturn(List.of());

            // Act
            List<Ingredient> result = underTest.findByCategory(category);

            // Assert
            verify(jpaRepository).findByCategory(category);

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findByName()")
    class FindByNameTests {
        @Test
        @DisplayName("Should return ingredient by name")
        void shouldReturnIngredientByName() {
            // Arrange
            Long id = 1L;
            String name = "Steak";
            IngredientEntity entity = new IngredientEntity(id, name, IngredientCategory.MEATS);

            when(jpaRepository.findByName(name)).thenReturn(Optional.of(entity));

            // Act
            Optional<Ingredient> result = underTest.findByName(name);

            // Assert
            verify(jpaRepository).findByName(name);

            assertThat(result).isPresent();
            assertThat(result.get().getId()).isEqualTo(id);
            assertThat(result.get().getName()).isEqualTo(name);
            assertThat(result.get().getCategory()).isEqualTo(IngredientCategory.MEATS);
        }

        @Test
        @DisplayName("Should return empty optional when ingredient is not found")
        void shouldReturnEmptyOptionalWhenIngredientIsNotFound() {
            // Arrange
            String name = "Unknown";

            when(jpaRepository.findByName(name)).thenReturn(Optional.empty());

            // Act
            Optional<Ingredient> result = underTest.findByName(name);

            // Assert
            verify(jpaRepository).findByName(name);

            assertThat(result).isNotPresent();
        }
    }

}
