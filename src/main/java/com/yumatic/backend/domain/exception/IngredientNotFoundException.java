package com.yumatic.backend.domain.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Custom exception class to handle the case where an ingredient is not found in the database.
 * This exception is annotated with @ResponseStatus, which marks the HTTP status code
 * to be returned when this exception is thrown.
 */
@ResponseStatus(HttpStatus.NOT_FOUND)
public class IngredientNotFoundException extends RuntimeException {

    public IngredientNotFoundException(String message) {
        super(message);
    }

}
