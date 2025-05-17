package com.yumatic.backend.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception class to handle the case where a user already exists with a given email.
 * This exception is annotated with @ResponseStatus, which marks the HTTP status code
 * to be returned when this exception is thrown.
 */
@ResponseStatus(HttpStatus.BAD_REQUEST)
public class EmailAlreadyExistsException extends RuntimeException {

    public EmailAlreadyExistsException(String email) {
        super("Email is already in use: " + email);
    }

}
