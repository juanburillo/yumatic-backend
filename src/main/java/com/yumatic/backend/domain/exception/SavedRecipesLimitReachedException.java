package com.yumatic.backend.domain.exception;

/**
 * Exception to be thrown when a free-plan user tries to save a recipe having reached the limit.
 */
public class SavedRecipesLimitReachedException extends RuntimeException {
    public SavedRecipesLimitReachedException() {
        super("You cannot save more recipes. The limit was reached.");
    }
}
