package com.yumatic.backend.domain.model;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Recipe {

    private UUID id;

    private User user;

    private String title;

    private String description;

    private MealType mealType; // Breakfast, Lunch, etc.

    private List<DietType> dietTypes; // Omnivore, Vegan, High-Protein, etc.

    private Integer calories;

    private List<String> ingredients;

    private String preparationGuide;

    private String finalTips; // Final tips for customization or serving.

}
