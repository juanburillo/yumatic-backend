package com.yumatic.backend.domain.exception;

import java.util.UUID;

/**
 * Exception to be thrown when a recipe is not found in the database.
 */
public class RecipeNotFoundException extends RuntimeException {

    public RecipeNotFoundException(UUID id) {
        super("Recipe not found: " + id.toString());
    }

    public RecipeNotFoundException(String shareId) {
        super("Recipe not found: " + shareId);
    }

}
