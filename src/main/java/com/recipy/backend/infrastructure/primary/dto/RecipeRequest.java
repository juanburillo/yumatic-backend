package com.recipy.backend.infrastructure.primary.dto;

import com.recipy.backend.domain.enums.DietType;
import com.recipy.backend.domain.enums.MealType;
import com.recipy.backend.domain.model.Ingredient;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipeRequest {

    private List<String> ingredients;

    @Builder.Default
    private MealType mealType = MealType.LUNCH;

    @Builder.Default
    private DietType dietType = DietType.OMNIVORE;

    @Builder.Default
    private Integer calories = 500;

}
