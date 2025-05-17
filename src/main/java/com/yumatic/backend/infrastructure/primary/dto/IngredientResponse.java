package com.yumatic.backend.infrastructure.primary.dto;

import com.yumatic.backend.domain.enums.IngredientCategory;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class IngredientResponse {

    private String name;

    private IngredientCategory category;

}
