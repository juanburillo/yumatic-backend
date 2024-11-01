package com.recipy.backend.infrastructure.primary.dto;

import com.recipy.backend.domain.enums.MealType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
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

    @Schema(description = "List of ingredient names",
            example = "[\"Chicken\", \"Rice\"]")
    @NotEmpty(message = "Ingredients cannot be empty")
    @NotNull(message = "Ingredients cannot be null")
    private List<String> ingredients;

    @Schema(description = "Meal type for the recipe",
            example = "LUNCH",
            allowableValues = {"BREAKFAST", "LUNCH", "DINNER", "DESSERT", "SNACK", "BEVERAGE"})
    @NotNull(message = "Meal type cannot be null")
    private String mealType;

    @Schema(description = "Diet type for the recipe",
            example = "VEGAN",
            allowableValues = {"OMNIVORE", "VEGAN", "VEGETARIAN", "GLUTEN_FREE", "DAIRY_FREE", "FODMAP",
                    "LOW_CARB", "HIGH_CARB", "LOW_FAT", "HIGH_FAT", "LOW_PROTEIN", "HIGH_PROTEIN"})
    @NotNull(message = "Diet type cannot be null")
    private String dietType;

    @Schema(description = "Target calorie count for the recipe",
            example = "500",
            minimum = "1",
            maximum = "3000")
    @Min(value = 1, message = "Calories must be greater than 0")
    @Max(value = 3000, message = "Calories must not be greater than 3000")
    @NotNull(message = "Calories cannot be null")
    private Integer calories;

}
