package com.mycompany.mygreeter.backend.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mycompany.mygreeter.backend.domain.exceptions.ValidationException;
import com.mycompany.mygreeter.backend.domain.values.UserId;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UserIdTest {

    @Test
    void parsesDigits() {
        assertThat(UserId.parse("42").value()).isEqualTo(42);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "abc", "-1", "0", "1.5", "1234567890", " 1"})
    void rejectsAnythingButAPositiveInteger(String text) {
        assertThatThrownBy(() -> UserId.parse(text))
            .isInstanceOf(ValidationException.class)
            .hasMessage("User id must be a positive integer");
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> UserId.parse(null)).isInstanceOf(ValidationException.class);
    }
}
