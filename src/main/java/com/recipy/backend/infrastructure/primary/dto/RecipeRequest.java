package com.recipy.backend.infrastructure.primary.dto;

import com.recipy.backend.domain.enums.DietType;
import com.recipy.backend.domain.enums.MealType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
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

    @NotEmpty(message = "Ingredients cannot be empty")
    @NotNull(message = "Ingredients cannot be null")
    private List<String> ingredients;

    @NotNull(message = "Meal type cannot be null")
    private MealType mealType = MealType.LUNCH;

    @NotNull(message = "Diet type cannot be null")
    private DietType dietType = DietType.OMNIVORE;

    @Min(value = 1, message = "Calories must be greater than 0")
    @NotNull(message = "Calories cannot be null")
    private Integer calories = 500;

}
