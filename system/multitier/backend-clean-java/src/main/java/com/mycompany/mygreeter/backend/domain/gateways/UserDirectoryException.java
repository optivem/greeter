package com.mycompany.mygreeter.backend.domain.gateways;

public class UserDirectoryException extends GatewayException {

    public UserDirectoryException(String message) {
        super(message);
    }

    public UserDirectoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
