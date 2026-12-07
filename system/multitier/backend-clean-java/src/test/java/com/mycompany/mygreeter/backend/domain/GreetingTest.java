package com.mycompany.mygreeter.backend.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.mycompany.mygreeter.backend.domain.entities.Greeting;
import com.mycompany.mygreeter.backend.domain.values.UserId;
import com.mycompany.mygreeter.backend.domain.values.UserName;
import java.time.Instant;
import org.junit.jupiter.api.Test;

class GreetingTest {

    @Test
    void greetsTheUserByName() {
        var greeting = new Greeting(new UserId(1), new UserName("Leanne Graham"), Instant.now());

        assertThat(greeting.message()).isEqualTo("Hello, Leanne Graham!");
    }

    @Test
    void aUserNameCannotBeBlank() {
        assertThatThrownBy(() -> new UserName(" ")).isInstanceOf(IllegalArgumentException.class);
    }
}
