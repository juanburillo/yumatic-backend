package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.exception.IngredientNotFoundException;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.repository.IngredientRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("IngredientServiceImpl")
class IngredientServiceImplTest {

    @Mock
    private IngredientRepository ingredientRepository;

    @InjectMocks
    private IngredientServiceImpl underTest;

    @Nested
    @DisplayName("findAll()")
    class FindAllTests {
        @Test
        @DisplayName("Should return all ingredients when repository contains data")
        void shouldReturnAllIngredientsWhenRepositoryContainsData() {
            // Arrange
            List<Ingredient> expectedIngredients = List.of(
                    new Ingredient(1L, "Rice", IngredientCategory.GRAINS),
                    new Ingredient(2L, "Steak", IngredientCategory.MEATS)
            );

            when(ingredientRepository.findAll()).thenReturn(expectedIngredients);

            // Act
            List<Ingredient> result = underTest.findAll();

            // Assert
            verify(ingredientRepository).findAll();

            assertThat(result)
                    .hasSize(2)
                    .extracting(Ingredient::getId, Ingredient::getName, Ingredient::getCategory)
                    .containsExactly(
                            tuple(1L, "Rice", IngredientCategory.GRAINS),
                            tuple(2L, "Steak", IngredientCategory.MEATS)
                    );
        }

        @Test
        @DisplayName("Should return empty list when repository is empty")
        void shouldReturnEmptyListWhenRepositoryIsEmpty() {
            // Arrange
            when(ingredientRepository.findAll()).thenReturn(List.of());

            // Act
            List<Ingredient> result = underTest.findAll();

            // Assert
            verify(ingredientRepository).findAll();

            assertThat(result).isEmpty();
        }
    }

    @Nested
    @DisplayName("findByCategory()")
    class FindByCategoryTests {
        @Test
        @DisplayName("Should return ingredients of specific category when category exists")
        void shouldReturnIngredientsOfSpecificCategoryWhenCategoryExists() {
            // Arrange
            IngredientCategory category = IngredientCategory.MEATS;
            List<Ingredient> expectedIngredients = List.of(
                new Ingredient(1L, "Steak", category),
                new Ingredient(2L, "Bacon", category)
            );

            when(ingredientRepository.findByCategory(category)).thenReturn(expectedIngredients);

            // Act
            List<Ingredient> result = underTest.findByCategory(category);

            // Assert
            verify(ingredientRepository).findByCategory(category);

            assertThat(result)
                    .hasSize(2)
                    .allSatisfy(ingredient -> assertThat(ingredient.getCategory()).isEqualTo(category));
        }

        @Test
        @DisplayName("Should return empty list when no ingredients match category")
        void shouldReturnEmptyListWhenNoIngredientsMatchCategory() {
            // Arrange
            IngredientCategory category = IngredientCategory.VEGETABLES;

            when(ingredientRepository.findByCategory(category)).thenReturn(List.of());

            // Act
            List<Ingredient> result = underTest.findByCategory(category);

            // Assert
            verify(ingredientRepository).findByCategory(category);

            assertThat(result).isEmpty();
        }

        @ParameterizedTest(name = "Category: {0}")
        @EnumSource(IngredientCategory.class)
        @DisplayName("Should handle all ingredient categories correctly")
        void shouldHandleAllIngredientCategoriesCorrectly(IngredientCategory category) {
            // Arrange
            Ingredient expectedIngredient = new Ingredient(1L, "Test", category);

            when(ingredientRepository.findByCategory(category)).thenReturn(List.of(expectedIngredient));

            // Act
            List<Ingredient> result = underTest.findByCategory(category);

            // Assert
            verify(ingredientRepository).findByCategory(category);

            assertThat(result)
                    .hasSize(1)
                    .allSatisfy(ingredient -> assertThat(ingredient.getCategory()).isEqualTo(category));
        }
    }

    @Nested
    @DisplayName("findByName()")
    class FindByNameTests {
        @Test
        @DisplayName("Should return ingredient when ingredient with given name exists")
        void shouldReturnIngredientWhenIngredientWithGivenNameExists() {
            // Arrange
            Long id = 1L;
            String name = "Steak";
            Ingredient expectedIngredient = new Ingredient(1L, name, IngredientCategory.MEATS);

            when(ingredientRepository.findByName(name)).thenReturn(Optional.of(expectedIngredient));

            // Act
            Ingredient result = underTest.findByName(name);

            // Assert
            verify(ingredientRepository).findByName(name);

            assertThat(result)
                    .isNotNull()
                    .satisfies(ingredient -> {
                        assertThat(ingredient.getId()).isEqualTo(id);
                        assertThat(ingredient.getName()).isEqualTo(name);
                        assertThat(ingredient.getCategory()).isEqualTo(IngredientCategory.MEATS);
                    });
        }

        @Test
        @DisplayName("Should throw IngredientNotFoundException when ingredient does not exist")
        void shouldThrowIngredientNotFoundExceptionWhenIngredientDoesNotExist() {
            // Arrange
            String nonExistentName = "NonExistent";

            when(ingredientRepository.findByName(nonExistentName)).thenReturn(Optional.empty());

            // Act & Assert
            assertThatThrownBy(() -> underTest.findByName(nonExistentName))
                    .isInstanceOf(IngredientNotFoundException.class)
                    .hasMessage("Ingredient not found: " + nonExistentName);

            verify(ingredientRepository).findByName(nonExistentName);
        }
    }

}
