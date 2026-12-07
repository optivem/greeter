package com.mycompany.mygreeter.backend.domain.entities;

import com.mycompany.mygreeter.backend.domain.values.UserId;
import com.mycompany.mygreeter.backend.domain.values.UserName;
import java.time.Instant;

/** One greeting served: who was greeted and when. */
public record Greeting(UserId userId, UserName userName, Instant greetedAt) {

    public Greeting {
        if (userId == null || userName == null || greetedAt == null) {
            throw new IllegalArgumentException("A greeting needs a user id, a user name and a time");
        }
    }

    public String message() {
        return "Hello, " + userName.value() + "!";
    }
}
