package com.yumatic.backend.domain.enums;

/**
 * Whether a shared recipe may be indexed by search engines.
 */
public enum IndexStatus {
    NONE, // Not shared.
    PENDING, // Shared, waiting for review.
    APPROVED, // Shared and indexable.
    REJECTED // Shared, but kept out of search engines.
}
