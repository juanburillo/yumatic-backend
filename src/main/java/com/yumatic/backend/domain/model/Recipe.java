package com.yumatic.backend.domain.model;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.IndexStatus;
import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.enums.MealType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Recipe {

    private UUID id;

    private User user;

    private String title;

    private String description;

    private MealType mealType; // Breakfast, Lunch, etc.

    private List<DietType> dietTypes; // Omnivore, Vegan, High-Protein, etc.

    private Integer calories; // Per serving.

    private List<String> ingredients;

    private String preparationGuide;

    private String finalTips; // Final tips for customization or serving.

    private Integer servings;

    private Integer prepMinutes;

    private Integer cookMinutes;

    private Language language; // Language the recipe was generated in.

    private boolean verified; // Content is exactly what the generator produced.

    private String shareId; // Public identifier; null when not shared.

    private Instant sharedAt;

    private IndexStatus indexStatus = IndexStatus.NONE;

    private Instant indexReviewedAt;

    public Recipe(UUID id, User user, String title, String description, MealType mealType,
                  List<DietType> dietTypes, Integer calories, List<String> ingredients,
                  String preparationGuide, String finalTips) {
        this(id, user, title, description, mealType, dietTypes, calories, ingredients, preparationGuide, finalTips,
                null, null, null, null, false, null, null, IndexStatus.NONE, null);
    }

    /**
     * Only verified recipes with a known language can be shared publicly.
     */
    public boolean isShareable() {
        return verified && language != null;
    }

}
