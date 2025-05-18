package com.yumatic.backend.infrastructure.primary.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.*;

import java.util.List;

@Getter
@Setter
@EqualsAndHashCode
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RecipeRequest {

    @Schema(description = "List of ingredient names", example = "[\"Chicken\", \"Rice\"]")
    @NotEmpty(message = "Ingredients must be specified")
    private List<@NotBlank String> ingredients;

    @Schema(description = "Meal type for the recipe",
            example = "LUNCH",
            allowableValues = {"BREAKFAST", "LUNCH", "DINNER", "DESSERT", "SNACK", "BEVERAGE"})
    @NotBlank(message = "Meal type must be specified")
    private String mealType;

    @Schema(description = "Diet type for the recipe",
            example = "VEGAN",
            allowableValues = {"OMNIVORE", "VEGAN", "VEGETARIAN", "GLUTEN_FREE", "DAIRY_FREE", "FODMAP",
                    "LOW_CARB", "HIGH_CARB", "LOW_FAT", "HIGH_FAT", "LOW_PROTEIN", "HIGH_PROTEIN"})
    @NotBlank(message = "Diet type must be specified")
    private String dietType;

    @Schema(description = "Target calorie count for the recipe",
            example = "500",
            minimum = "1",
            maximum = "2500")
    @NotNull(message = "Calories must be specified")
    @Min(value = 1, message = "Calories must be at least 1")
    @Max(value = 2500, message = "Calories must be at most 2500")
    private Integer calories;

}
