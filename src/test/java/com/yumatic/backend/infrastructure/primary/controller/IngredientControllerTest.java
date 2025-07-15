package com.yumatic.backend.infrastructure.primary.controller;

import com.yumatic.backend.domain.enums.IngredientCategory;
import com.yumatic.backend.domain.exception.IngredientNotFoundException;
import com.yumatic.backend.domain.model.Ingredient;
import com.yumatic.backend.domain.service.IngredientService;
import com.yumatic.backend.infrastructure.primary.dto.GetIngredientResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.assertj.core.api.InstanceOfAssertFactories.LIST;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("IngredientController")
class IngredientControllerTest {

    @Mock
    private IngredientService ingredientService;

    @InjectMocks
    private IngredientController underTest;

    @Test
    @DisplayName("Should return ingredient by name")
    void shouldReturnIngredientByName() {
        // Arrange
        Long id = 1L;
        String name = "Steak";
        Ingredient ingredient = new Ingredient(1L, name, IngredientCategory.MEATS);

        when(ingredientService.findByName(name)).thenReturn(ingredient);

        // Act
        Object result = underTest.findIngredients(name, null);

        // Assert
        verify(ingredientService).findByName(name);

        assertThat(result)
                .isInstanceOf(GetIngredientResponse.class)
                .extracting("id", "name", "category")
                .containsExactly(id, name, IngredientCategory.MEATS);
    }

    @Test
    @DisplayName("Should throw IngredientNotFoundException when ingredient does not exist")
    void shouldThrowIngredientNotFoundExceptionWhenIngredientDoesNotExist() {
        // Arrange
        String name = "Nonexistent";

        when(ingredientService.findByName(name)).thenThrow(new IngredientNotFoundException(name));

        // Act & Assert
        assertThatThrownBy(() -> underTest.findIngredients(name, null))
                .isInstanceOf(IngredientNotFoundException.class)
                .hasMessage("Ingredient not found: " + name);
    }

    @Test
    @DisplayName("Should return ingredients by category")
    void shouldReturnIngredientsByCategory() {
        // Arrange
        IngredientCategory category = IngredientCategory.MEATS;
        List<Ingredient> ingredients = List.of(
                new Ingredient(1L, "Steak", category),
                new Ingredient(2L, "Bacon", category)
        );

        when(ingredientService.findByCategory(category)).thenReturn(ingredients);

        // Act
        Object result = underTest.findIngredients(null, String.valueOf(category));

        // Assert
        verify(ingredientService).findByCategory(category);

        assertThat(result)
                .asInstanceOf(LIST)
                .hasSize(2)
                .allSatisfy(ingredient -> {
                   assertThat(ingredient).isInstanceOf(GetIngredientResponse.class);
                });
    }

    @Test
    @DisplayName("Should return all ingredients when no param is provided")
    void shouldReturnAllIngredientsWhenNoParamIsProvided() {
        // Arrange
        List<Ingredient> ingredients = List.of(
                new Ingredient(1L, "Rice", IngredientCategory.GRAINS),
                new Ingredient(2L, "Lettuce", IngredientCategory.VEGETABLES)
        );

        when(ingredientService.findAll()).thenReturn(ingredients);

        // Act
        Object result = underTest.findIngredients(null, null);

        // Assert
        verify(ingredientService).findAll();

        assertThat(result)
                .asInstanceOf(LIST)
                .hasSize(2)
                .allSatisfy(ingredient -> {
                   assertThat(ingredient).isInstanceOf(GetIngredientResponse.class);
                });
    }

    @Test
    @DisplayName("Should return empty list when repository is empty")
    void shouldReturnEmptyListWhenRepositoryIsEmpty() {
        // Arrange
        when(ingredientService.findAll()).thenReturn(List.of());

        // Act
        Object result = underTest.findIngredients(null, null);

        // Assert
        verify(ingredientService).findAll();

        assertThat(result)
                .asInstanceOf(LIST)
                .isEmpty();
    }

    @Test
    @DisplayName("Should throw ResponseStatusException when category is invalid")
    void shouldThrowResponseStatusExceptionWhenCategoryIsInvalid() {
        // Arrange
        String invalidCategory = "INVALID_CATEGORY";

        // Act & Assert
        assertThatThrownBy(() -> underTest.findIngredients(null, invalidCategory))
                .isInstanceOf(ResponseStatusException.class)
                .hasMessage("400 BAD_REQUEST \"Invalid ingredient category: INVALID_CATEGORY\"");

        verifyNoInteractions(ingredientService);
    }

}
