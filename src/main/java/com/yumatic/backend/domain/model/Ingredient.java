package com.yumatic.backend.domain.model;

import com.yumatic.backend.domain.enums.IngredientCategory;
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

}
