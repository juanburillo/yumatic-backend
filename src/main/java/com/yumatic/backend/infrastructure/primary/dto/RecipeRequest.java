package com.yumatic.backend.infrastructure.primary.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipeRequest {

    @NotEmpty(message = "Ingredients must be specified") // TODO improve ingredient validation.
    private List<@NotBlank(message = "Every ingredient must be specified") String> ingredients;

    @NotBlank(message = "Meal type must be specified") // TODO try using the actual enum instead of String.
    @Size(max = 32, message = "Meal type must not exceed 32 characters")
    private String mealType;

    @NotBlank(message = "Diet type must be specified")
    @Size(max = 32, message = "Diet type must not exceed 32 characters")
    private String dietType;

    @NotNull(message = "Calories must be specified")
    @Min(value = 1, message = "Calories must be at least 1")
    @Max(value = 2500, message = "Calories must be at most 2500") // TODO increase calorie max limit.
    private Integer calories;

}
