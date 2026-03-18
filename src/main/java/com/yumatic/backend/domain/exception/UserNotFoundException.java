package com.yumatic.backend.domain.exception;

import java.util.UUID;

/**
 * Exception to be thrown when a user is not found in the database.
 */
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException(UUID id) {
        super("User not found: " + id);
    }
}
