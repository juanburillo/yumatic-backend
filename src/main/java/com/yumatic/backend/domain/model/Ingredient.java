package com.yumatic.backend.domain.model;

import com.yumatic.backend.domain.enums.IngredientCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Ingredient {

    private String name;

    private IngredientCategory category;

}
