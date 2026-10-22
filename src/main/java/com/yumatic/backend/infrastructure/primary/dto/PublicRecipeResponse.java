package com.yumatic.backend.infrastructure.primary.dto;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.enums.MealType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;

/**
 * A shared recipe as anyone may see it. Never contains owner data.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PublicRecipeResponse {

    private String shareId;

    private String title;

    private String description;

    private MealType mealType;

    private List<DietType> dietTypes;

    private Integer calories;

    private List<String> ingredients;

    private String preparationGuide;

    private String finalTips;

    private Integer servings;

    private Integer prepMinutes;

    private Integer cookMinutes;

    private Language language;

    private boolean indexable; // Approved for search engines.

    private Instant sharedAt;

}
