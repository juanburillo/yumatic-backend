package com.recipy.backend.domain.model;

import com.recipy.backend.domain.enums.IngredientCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ingredient {

    private String name; // Name of the ingredient (e.g., Tomato, Chicken, etc.).

    private IngredientCategory category; // Category of the ingredient (e.g., Vegetable, Dairy, etc.).

    private String iconUrl; // URL to an icon representing the ingredient.

}
