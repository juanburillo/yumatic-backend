package com.yumatic.backend.domain.exception;

/**
 * Exception to be thrown when a recipe is not found in the database.
 */
public class RecipeNotFoundException extends RuntimeException {

    public RecipeNotFoundException(String id) {
        super("Recipe not found: " + id);
    }

}
