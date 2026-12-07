package com.mycompany.mygreeter.backend.domain.values;

import com.mycompany.mygreeter.backend.domain.exceptions.ValidationException;
import java.util.regex.Pattern;

/** A JSONPlaceholder user id: one to nine digits, as the greeting API accepts it (0 is valid and resolves to 404, as in the monolith). */
public record UserId(long value) {

    private static final Pattern DIGITS = Pattern.compile("[0-9]{1,9}");
    private static final String FIELD = "userId";
    private static final String MESSAGE = "User id must be a positive integer";

    public UserId {
        if (value < 0) {
            throw new ValidationException(FIELD, MESSAGE);
        }
    }

    public static UserId parse(String text) {
        if (text == null || !DIGITS.matcher(text).matches()) {
            throw new ValidationException(FIELD, MESSAGE);
        }
        return new UserId(Long.parseLong(text));
    }

    @Override
    public String toString() {
        return Long.toString(value);
    }
}
