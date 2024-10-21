package com.recipy.backend.infrastructure.primary.dto;

import com.recipy.backend.domain.enums.IngredientCategory;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IngredientResponse {

    private String name;

    private IngredientCategory category;

    private String iconUrl;

}
