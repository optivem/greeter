package com.mycompany.mygreeter.backend.core.exceptions;

/**
 * JSONPlaceholder could not answer: it is unreachable, timed out, or returned an error status.
 * A user it reports as missing (404) is not this; that is {@link UnknownUserException}.
 */
public class JsonPlaceholderUnavailableException extends RuntimeException {
    public JsonPlaceholderUnavailableException(String message) {
        super(message);
    }

    public JsonPlaceholderUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
