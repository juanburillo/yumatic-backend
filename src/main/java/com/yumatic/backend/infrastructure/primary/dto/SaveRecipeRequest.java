package com.yumatic.backend.infrastructure.primary.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaveRecipeRequest {

    private String title;

    private String description;

    private String mealType;

    private String dietType;

    private Integer calories;

    private List<String> ingredients;

    private String preparationGuide;

    private String finalTips;

}
