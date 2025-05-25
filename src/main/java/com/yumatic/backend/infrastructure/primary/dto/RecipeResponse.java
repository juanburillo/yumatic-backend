package com.yumatic.backend.infrastructure.primary.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.infrastructure.primary.deserializer.DietTypeDeserializer;
import com.yumatic.backend.infrastructure.primary.deserializer.MealTypeDeserializer;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipeResponse {

    private String title;

    private String description;

    @JsonDeserialize(using = MealTypeDeserializer.class)
    private MealType mealType;

    @JsonDeserialize(using = DietTypeDeserializer.class)
    private DietType dietType;

    private Integer calories;

    private List<String> ingredients;

    private String preparationGuide;

    private String finalTips;

}
