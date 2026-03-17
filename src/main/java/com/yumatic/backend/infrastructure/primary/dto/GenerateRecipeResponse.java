package com.yumatic.backend.infrastructure.primary.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.infrastructure.primary.deserializer.DietTypeDeserializer;
import com.yumatic.backend.infrastructure.primary.deserializer.MealTypeDeserializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GenerateRecipeResponse {

    private String title;

    private String description;

    @JsonDeserialize(using = MealTypeDeserializer.class)
    private MealType mealType;

    @JsonDeserialize(contentUsing = DietTypeDeserializer.class)
    private List<DietType> dietTypes;

    private Integer calories;

    private List<String> ingredients;

    private String preparationGuide;

    private String finalTips;

}
