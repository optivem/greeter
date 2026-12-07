package com.mycompany.mygreeter.backend.domain.values;

/** The name the user directory holds for a user. */
public record UserName(String value) {

    public UserName {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("A user name cannot be blank");
        }
    }

    @Override
    public String toString() {
        return value;
    }
}
