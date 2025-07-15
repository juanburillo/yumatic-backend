package com.yumatic.backend.infrastructure.primary.dto;

import com.yumatic.backend.domain.enums.IngredientCategory;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class GetIngredientResponse {

    private Long id;

    private String name;

    private IngredientCategory category;

}
