package com.yumatic.backend.domain.exception;

/**
 * Exception to be thrown when authentication fails due to invalid user credentials.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid email or password.");
    }

}
