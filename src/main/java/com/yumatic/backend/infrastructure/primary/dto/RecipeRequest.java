package com.yumatic.backend.infrastructure.primary.dto;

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

    @NotEmpty(message = "Ingredients must be specified")
    private List<@NotBlank String> ingredients;

    @NotBlank(message = "Meal type must be specified")
    private String mealType;

    @NotBlank(message = "Diet type must be specified")
    private String dietType;

    @NotNull(message = "Calories must be specified")
    @Min(value = 1, message = "Calories must be at least 1")
    @Max(value = 2500, message = "Calories must be at most 2500")
    private Integer calories;

}
