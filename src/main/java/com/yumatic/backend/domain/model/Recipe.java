package com.yumatic.backend.domain.model;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Recipe {

    private UUID id;

    private User owner;

    private String title;

    private String description;

    private MealType mealType; // Breakfast, Lunch, etc.

    private DietType dietType; // Omnivore, Vegan, High-Protein, etc.

    private Integer calories;

    private List<Ingredient> ingredients;

    private String preparationGuide;

    private String finalTips; // Final tips for customization or serving.

}
