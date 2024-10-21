package com.recipy.backend.infrastructure.secondary.repository;

import com.recipy.backend.domain.enums.IngredientCategory;
import com.recipy.backend.domain.model.Ingredient;
import com.recipy.backend.infrastructure.secondary.entity.IngredientEntity;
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
public class IngredientPersistenceAdapterTest {

    @Mock
    private JpaIngredientRepository jpaIngredientRepository;

    @InjectMocks
    private IngredientPersistenceAdapter underTest;

    @Test
    void testFindAll() {
        // Arrange
        IngredientEntity ingredientEntity1 = IngredientEntity.builder()
                .name("Rice")
                .category(IngredientCategory.GRAINS)
                .iconUrl("rice.svg")
                .build();

        IngredientEntity ingredientEntity2 = IngredientEntity.builder()
                .name("Chicken")
                .category(IngredientCategory.MEATS)
                .iconUrl("chicken.svg")
                .build();

        when(jpaIngredientRepository.findAll()).thenReturn(List.of(ingredientEntity1, ingredientEntity2));

        // Act
        List<Ingredient> result = underTest.findAll();

        // Assert
        verify(jpaIngredientRepository, times(1)).findAll();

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

        IngredientEntity ingredientEntity = IngredientEntity.builder()
                .name("Chicken")
                .category(category)
                .iconUrl("chicken.svg")
                .build();

        when(jpaIngredientRepository.findByCategory(category)).thenReturn(List.of(ingredientEntity));

        // Act
        List<Ingredient> result = underTest.findByCategory(category);

        // Assert
        verify(jpaIngredientRepository, times(1)).findByCategory(category);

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

        IngredientEntity ingredientEntity = IngredientEntity.builder()
                .name(name)
                .category(IngredientCategory.MEATS)
                .iconUrl("chicken.svg")
                .build();

        when(jpaIngredientRepository.findByName(name)).thenReturn(Optional.of(ingredientEntity));

        // Act
        Optional<Ingredient> result = underTest.findByName(name);

        // Assert
        verify(jpaIngredientRepository, times(1)).findByName(name);

        assertTrue(result.isPresent());

        assertEquals(name, result.get().getName());
        assertEquals(IngredientCategory.MEATS, result.get().getCategory());
        assertEquals("chicken.svg", result.get().getIconUrl());
    }

}
