package com.yumatic.backend.infrastructure.secondary.entity;

import com.yumatic.backend.domain.enums.IngredientCategory;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "ingredients")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IngredientEntity {

    @Id
    @Column(length = 32)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private IngredientCategory category;

}
