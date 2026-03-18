package com.yumatic.backend.domain.exception;

/**
 * Exception to be thrown when a user tries to delete their account with an active subscription.
 */
public class ActiveSubscriptionException extends RuntimeException {
    public ActiveSubscriptionException() {
        super("Account cannot be deleted since it has an active Pro subscription.");
    }
}
