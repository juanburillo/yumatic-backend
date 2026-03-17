package com.yumatic.backend.domain.exception;

/**
 * Exception to be thrown when recipe generation fails (e.g. AI client returns no result).
 */
public class RecipeGenerationFailedException extends RuntimeException {

    public RecipeGenerationFailedException() {
        super("Recipe generation failed. Please try again.");
    }

}
