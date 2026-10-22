package com.yumatic.backend.infrastructure.primary.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.infrastructure.primary.deserializer.DietTypeDeserializer;
import com.yumatic.backend.infrastructure.primary.deserializer.MealTypeDeserializer;
import com.yumatic.backend.domain.enums.Language;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GenerateRecipeResponse {

    private String title;

    private String description;

    @JsonDeserialize(using = MealTypeDeserializer.class)
    private MealType mealType;

    @JsonDeserialize(contentUsing = DietTypeDeserializer.class)
    private List<DietType> dietTypes;

    private Integer calories;

    private List<String> ingredients;

    private String preparationGuide;

    private String finalTips;

    private Integer servings;

    private Integer prepMinutes;

    private Integer cookMinutes;

    private Language language; // Set by the backend, not by the generator.

    private String signature; // Set by the backend; send it back when saving to mark the recipe as verified.

    public GenerateRecipeResponse(String title, String description, MealType mealType, List<DietType> dietTypes,
                                  Integer calories, List<String> ingredients, String preparationGuide,
                                  String finalTips) {
        this(title, description, mealType, dietTypes, calories, ingredients, preparationGuide, finalTips,
                null, null, null, null, null);
    }
}
