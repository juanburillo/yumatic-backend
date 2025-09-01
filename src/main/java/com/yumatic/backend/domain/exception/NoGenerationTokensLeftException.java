package com.yumatic.backend.domain.exception;

/**
 * Exception to be thrown when a user tries to generate a recipe with no generation tokens left.
 */
public class NoGenerationTokensLeftException extends RuntimeException {

    public NoGenerationTokensLeftException() {
        super("You used all your generation tokens for today. Try again tomorrow.");
    }

}
