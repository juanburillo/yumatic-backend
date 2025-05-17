package com.yumatic.backend.domain.exception;

/**
 * Exception to be thrown when an email is already registered in the database.
 */
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("Email is already in use: " + email);
    }

}
