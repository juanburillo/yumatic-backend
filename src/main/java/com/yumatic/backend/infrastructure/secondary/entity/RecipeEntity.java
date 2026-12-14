package com.yumatic.backend.infrastructure.secondary.entity;

import com.yumatic.backend.domain.enums.DietType;
import com.yumatic.backend.domain.enums.IndexStatus;
import com.yumatic.backend.domain.enums.Language;
import com.yumatic.backend.domain.enums.MealType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "recipes")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecipeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(name = "meal_type", nullable = false, length = 32)
    private MealType mealType;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recipe_diet_types", joinColumns = @JoinColumn(name = "recipe_id"))
    @Enumerated(EnumType.STRING)
    @Column(name = "diet_type", nullable = false, length = 32)
    private List<DietType> dietTypes;

    @Column(nullable = false)
    private Integer calories;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "recipe_ingredients", joinColumns = @JoinColumn(name = "recipe_id"))
    @Column(name = "ingredient", nullable = false)
    private List<String> ingredients;

    @Column(name = "preparation_guide", nullable = false, columnDefinition = "TEXT")
    private String preparationGuide;

    @Column(name = "final_tips", nullable = false)
    private String finalTips;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Enumerated(EnumType.STRING)
    @Column(length = 16)
    private Language language;

    private Integer servings;

    @Column(name = "prep_minutes")
    private Integer prepMinutes;

    @Column(name = "cook_minutes")
    private Integer cookMinutes;

    @Column(nullable = false)
    private boolean verified;

    @Column(name = "share_id", unique = true, length = 12)
    private String shareId;

    @Column(name = "shared_at")
    private Instant sharedAt;

    @Enumerated(EnumType.STRING)
    @Column(name = "index_status", nullable = false, length = 16)
    private IndexStatus indexStatus = IndexStatus.NONE;

    @Column(name = "index_reviewed_at")
    private Instant indexReviewedAt;

    public RecipeEntity(UUID id, UserEntity user, String title, String description, MealType mealType,
                        List<DietType> dietTypes, Integer calories, List<String> ingredients,
                        String preparationGuide, String finalTips, LocalDateTime createdAt) {
        this(id, user, title, description, mealType, dietTypes, calories, ingredients, preparationGuide, finalTips,
                createdAt, null, null, null, null, false, null, null, IndexStatus.NONE, null);
    }

}
