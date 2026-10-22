package com.yumatic.backend.infrastructure.primary.dto;

import com.yumatic.backend.domain.enums.Language;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Minimal data for listing indexable recipes in the sitemap.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class IndexedRecipeResponse {

    private String shareId;

    private String title;

    private Language language;

    private Instant reviewedAt;

}
