package com.yumatic.backend.domain.exception;

/**
 * Exception to be thrown when an ingredient is not found in the database.
 */
public class IngredientNotFoundException extends RuntimeException {

    public IngredientNotFoundException(String name) {
        super("Ingredient not found: " + name);
    }

}
