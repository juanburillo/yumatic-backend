package com.yumatic.backend.domain.exception;

/**
 * Exception to be thrown when trying to access a token that is not valid or does not exist.
 */
public class InvalidTokenException extends RuntimeException {
    public InvalidTokenException() {
        super("Invalid or expired token.");
    }
}
