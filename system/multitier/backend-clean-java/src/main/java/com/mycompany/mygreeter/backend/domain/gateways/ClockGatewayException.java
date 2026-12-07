package com.mycompany.mygreeter.backend.domain.gateways;

public class ClockGatewayException extends GatewayException {

    public ClockGatewayException(String message) {
        super(message);
    }

    public ClockGatewayException(String message, Throwable cause) {
        super(message, cause);
    }
}
