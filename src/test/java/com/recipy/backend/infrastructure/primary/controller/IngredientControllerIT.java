package com.recipy.backend.infrastructure.primary.controller;

import com.recipy.backend.domain.enums.IngredientCategory;
import com.recipy.backend.domain.exception.IngredientNotFoundException;
import com.recipy.backend.domain.model.Ingredient;
import com.recipy.backend.domain.service.IngredientService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.HttpStatus;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
public class IngredientControllerIT {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private IngredientService ingredientService;

    private Ingredient ingredient1;
    private Ingredient ingredient2;

    @BeforeEach
    void setUp() {
        ingredient1 = Ingredient.builder()
                .name("Chicken")
                .category(IngredientCategory.MEATS)
                .iconUrl("chicken.svg")
                .build();

        ingredient2 = Ingredient.builder()
                .name("Rice")
                .category(IngredientCategory.GRAINS)
                .iconUrl("rice.svg")
                .build();
    }

    @Test
    void testFindAll() throws Exception {
        // Arrange
        when(ingredientService.findAll()).thenReturn(List.of(ingredient1, ingredient2));

        // Act & Assert
        mockMvc.perform(get("/api/v1/ingredients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].name").value("Chicken"))
                .andExpect(jsonPath("$[0].category").value("MEATS"))
                .andExpect(jsonPath("$[0].iconUrl").value("chicken.svg"))
                .andExpect(jsonPath("$[1].name").value("Rice"))
                .andExpect(jsonPath("$[1].category").value("GRAINS"))
                .andExpect(jsonPath("$[1].iconUrl").value("rice.svg"));
    }

    @Test
    void testFindByCategory() throws Exception {
        // Arrange
        IngredientCategory category = IngredientCategory.MEATS;

        when(ingredientService.findByCategory(category)).thenReturn(List.of(ingredient1));

        // Act & Assert
        mockMvc.perform(get("/api/v1/ingredients/category").param("category", String.valueOf(category)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].name").value("Chicken"))
                .andExpect(jsonPath("$[0].category").value(String.valueOf(category)))
                .andExpect(jsonPath("$[0].iconUrl").value("chicken.svg"));
    }

    @Test
    void testFindByName() throws Exception {
        // Arrange
        String name = "Chicken";

        when(ingredientService.findByName(name)).thenReturn(ingredient1);

        // Act & Assert
        mockMvc.perform(get("/api/v1/ingredients/name").param("name", name))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value(name))
                .andExpect(jsonPath("$.category").value("MEATS"))
                .andExpect(jsonPath("$.iconUrl").value("chicken.svg"));
    }

    @Test
    void testInvalidIngredientCategoryReturns400() throws Exception {
        // Arrange
        String category = "Nonexistent category";

        // Act & Assert
        mockMvc.perform(get("/api/v1/ingredients/category").param("category", category))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testIngredientNotFoundReturns404() throws Exception {
        // Arrange
        String name = "Nonexistent ingredient";

        when(ingredientService.findByName(name)).thenThrow(new IngredientNotFoundException("Ingredient with name '" + name + "' not found."));

        // Act & Assert
        mockMvc.perform(get("/api/v1/ingredients/name").param("name", name))
                .andExpect(status().isNotFound());
    }

}
