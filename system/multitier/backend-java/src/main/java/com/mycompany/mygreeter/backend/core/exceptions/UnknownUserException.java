package com.mycompany.mygreeter.backend.core.exceptions;

/** JSONPlaceholder has no user with the id the caller asked to greet. */
public class UnknownUserException extends RuntimeException {
    public UnknownUserException(String userId) {
        super("User with id " + userId + " does not exist");
    }
}
