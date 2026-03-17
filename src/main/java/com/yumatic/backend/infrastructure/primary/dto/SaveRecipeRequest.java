package com.yumatic.backend.infrastructure.primary.dto;

import com.yumatic.backend.infrastructure.primary.validation.ValidationSequences;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaveRecipeRequest {

    @NotBlank(
            message = "Title must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    @Size(
            max = 255,
            message = "Title must not exceed 255 characters.",
            groups = ValidationSequences.SizeValidation.class
    )
    private String title;

    @NotBlank(
            message = "Description must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    @Size(
            max = 255,
            message = "Description must not exceed 255 characters.",
            groups = ValidationSequences.SizeValidation.class
    )
    private String description;

    @NotBlank(
            message = "Meal type must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    @Size(
            max = 32,
            message = "Meal type must not exceed 32 characters.",
            groups = ValidationSequences.SizeValidation.class
    )
    private String mealType;

    @NotEmpty(
            message = "Diet types must be specified",
            groups = ValidationSequences.BasicValidation.class
    )
    private List<
            @NotBlank(
                    message = "Every diet type must be specified.",
                    groups = ValidationSequences.BasicValidation.class
            )
            @Size(
                    max = 32,
                    message = "Diet types must not exceed 32 characters.",
                    groups = ValidationSequences.SizeValidation.class
            )
            String> dietTypes;

    @NotNull(
            message = "Calories must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    @Min(
            value = 1,
            message = "Calories must be at least 1.",
            groups = ValidationSequences.SizeValidation.class
    )
    @Max(
            value = 3500,
            message = "Calories must be at most 3500.",
            groups = ValidationSequences.SizeValidation.class
    )
    private Integer calories;

    @NotEmpty(
            message = "Ingredients must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    private List<
            @NotBlank(
                    message = "Every ingredient must be specified.",
                    groups = ValidationSequences.BasicValidation.class
            )
            @Size(
                    max = 255,
                    message = "Every ingredient must not exceed 255 characters.",
                    groups = ValidationSequences.SizeValidation.class
            )
            String> ingredients;

    @NotBlank(
            message = "Preparation guide must be specified.",
            groups = ValidationSequences.BasicValidation.class
    )
    private String preparationGuide;

    @Size(
            max = 255,
            message = "Final tips must not exceed 255 characters.",
            groups = ValidationSequences.SizeValidation.class
    )
    private String finalTips;

}
