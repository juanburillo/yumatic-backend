package com.yumatic.backend.domain.model;

import com.yumatic.backend.domain.enums.IngredientCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Ingredient {

    private Long id;

    private String name;

    private IngredientCategory category;

}
