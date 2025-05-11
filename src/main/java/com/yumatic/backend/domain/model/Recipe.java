package com.yumatic.backend.domain.model;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Recipe {

    private String title; // Title of the recipe.

    private String description; // Descriptive overview of the recipe.

    private MealType mealType; // Enum representing the meal type (e.g., Breakfast, Lunch, etc.).

    private DietType dietType; // Enum representing the dietary preferences (e.g., Vegan, High-Protein, etc.).

    private Integer calories; // Approximate total calories in the meal.

    private List<Ingredient> ingredients; // List of ingredients used in the recipe.

    private String preparationGuide; // Step-by-step guide to prepare the meal.

    private String finalTips; // Optional final tips for customization or serving.

}
