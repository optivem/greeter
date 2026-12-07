package com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.error;

public class JsonPlaceholderErrorResponse {
    private final String message;

    public JsonPlaceholderErrorResponse(String message) {
        this.message = message;
    }

    public String getMessage() {
        return message;
    }

    @Override
    public String toString() {
        return message != null ? message : "";
    }
}
