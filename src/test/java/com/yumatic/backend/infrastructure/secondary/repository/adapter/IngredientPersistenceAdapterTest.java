package com.yumatic.backend.infrastructure.secondary.repository.adapter;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.infrastructure.secondary.entity.IngredientEntity;
import com.yumatic.backend.infrastructure.secondary.repository.JpaIngredientRepository;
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

}
