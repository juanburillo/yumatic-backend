package com.yumatic.backend.infrastructure.primary.dto;

import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.MealType;
import com.yumatic.backend.domain.model.User;
import com.yumatic.backend.infrastructure.primary.deserializer.DietTypeDeserializer;
import com.yumatic.backend.infrastructure.primary.deserializer.MealTypeDeserializer;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class SaveRecipeResponse {

    private UUID id;

    private User user;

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
