package com.yumatic.backend.infrastructure.primary.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaveRecipeRequest {

    @NotBlank(message = "Title must be specified.")
    @Size(max = 255, message = "Title must not exceed 255 characters.")
    private String title;

    @NotBlank(message = "Description must be specified.")
    @Size(max = 255, message = "Description must not exceed 255 characters.")
    private String description;

    @NotBlank(message = "Meal type must be specified.")
    @Size(max = 32, message = "Meal type must not exceed 32 characters.")
    private String mealType;

    @NotBlank(message = "Diet type must be specified.")
    @Size(max = 32, message = "Diet type must not exceed 32 characters.")
    private String dietType;

    @NotNull(message = "Calories must be specified.")
    @Min(value = 1, message = "Calories must be at least 1.")
    @Max(value = 3500, message = "Calories must be at most 3500.")
    private Integer calories;

    @NotEmpty(message = "Ingredients must be specified.")
    private List<@NotBlank(message = "Every ingredient must be specified.") String> ingredients;

    @NotBlank(message = "Preparation guide must be specified.")
    private String preparationGuide;

    @Size(max = 255, message = "Final tips must not exceed 255 characters.")
    private String finalTips;

}
