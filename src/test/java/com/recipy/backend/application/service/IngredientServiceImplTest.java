package com.recipy.backend.application.service;

import com.recipy.backend.domain.enums.IngredientCategory;
import com.recipy.backend.domain.exception.IngredientNotFoundException;
import com.recipy.backend.domain.model.Ingredient;
import com.recipy.backend.domain.repository.IngredientRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class IngredientServiceImplTest {

    @Mock
    private IngredientRepository ingredientRepository;

    @InjectMocks
    private IngredientServiceImpl underTest;

    @Test
    void testFindAll() {
        // Arrange
        Ingredient ingredient1 = Ingredient.builder()
                .name("Rice")
                .category(IngredientCategory.GRAINS)
                .iconUrl("rice.svg")
                .build();

        Ingredient ingredient2 = Ingredient.builder()
                .name("Chicken")
                .category(IngredientCategory.MEATS)
                .iconUrl("chicken.svg")
                .build();

        when(ingredientRepository.findAll()).thenReturn(List.of(ingredient1, ingredient2));

        // Act
        List<Ingredient> result = underTest.findAll();

        // Assert
        verify(ingredientRepository, times(1)).findAll();

        assertNotNull(result);
        assertEquals(2, result.size());

        assertEquals("Rice", result.get(0).getName());
        assertEquals(IngredientCategory.GRAINS, result.get(0).getCategory());
        assertEquals("rice.svg", result.get(0).getIconUrl());

        assertEquals("Chicken", result.get(1).getName());
        assertEquals(IngredientCategory.MEATS, result.get(1).getCategory());
        assertEquals("chicken.svg", result.get(1).getIconUrl());
    }

    @Test
    void testFindByCategory() {
        // Arrange
        IngredientCategory category = IngredientCategory.MEATS;

        Ingredient ingredient = Ingredient.builder()
                .name("Chicken")
                .category(category)
                .iconUrl("chicken.svg")
                .build();

        when(ingredientRepository.findByCategory(category)).thenReturn(List.of(ingredient));

        // Act
        List<Ingredient> result = underTest.findByCategory(category);

        // Assert
        verify(ingredientRepository, times(1)).findByCategory(category);

        assertNotNull(result);
        assertEquals(1, result.size());

        assertEquals("Chicken", result.get(0).getName());
        assertEquals(category, result.get(0).getCategory());
        assertEquals("chicken.svg", result.get(0).getIconUrl());
    }

    @Test
    void testFindByName() {
        // Arrange
        String name = "Chicken";

        Ingredient ingredient = Ingredient.builder()
                .name(name)
                .category(IngredientCategory.MEATS)
                .iconUrl("chicken.svg")
                .build();

        when(ingredientRepository.findByName(name)).thenReturn(Optional.of(ingredient));

        // Act
        Ingredient result = underTest.findByName(name);

        // Assert
        verify(ingredientRepository, times(1)).findByName(name);

        assertNotNull(result);

        assertEquals(name, result.getName());
        assertEquals(IngredientCategory.MEATS, result.getCategory());
        assertEquals("chicken.svg", result.getIconUrl());
    }

    @Test
    void testIngredientNotFoundException() {
        // Arrange
        String name = "Non existing ingredient";

        when(ingredientRepository.findByName(name)).thenReturn(Optional.empty());

        // Act & Assert
        IngredientNotFoundException exception = assertThrows(IngredientNotFoundException.class, () -> underTest.findByName(name));
        verify(ingredientRepository, times(1)).findByName(name);
        assertEquals("Ingredient not found for name: Non existing ingredient", exception.getMessage());
    }

}
