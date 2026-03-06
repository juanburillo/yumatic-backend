package com.yumatic.backend.application.service;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.repository.IngredientRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.tuple;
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

}
