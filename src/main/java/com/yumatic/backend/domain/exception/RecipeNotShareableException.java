package com.yumatic.backend.domain.exception;

public class RecipeNotShareableException extends RuntimeException {

    public RecipeNotShareableException() {
        super("This recipe cannot be shared.");
    }

}
