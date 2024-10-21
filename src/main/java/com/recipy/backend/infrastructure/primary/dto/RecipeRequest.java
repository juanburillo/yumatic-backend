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

    private MealType mealType;

    private DietType dietType;

    private Integer calories;

}
