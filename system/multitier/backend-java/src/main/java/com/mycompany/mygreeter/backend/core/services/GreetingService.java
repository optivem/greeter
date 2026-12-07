package com.mycompany.mygreeter.backend.core.services;

import com.mycompany.mygreeter.backend.core.dtos.GreetingResponse;
import com.mycompany.mygreeter.backend.core.entities.Greeting;
import com.mycompany.mygreeter.backend.core.exceptions.UnknownUserException;
import com.mycompany.mygreeter.backend.core.exceptions.ValidationException;
import com.mycompany.mygreeter.backend.core.repositories.GreetingRepository;
import com.mycompany.mygreeter.backend.core.services.external.JsonPlaceholderClient;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.regex.Pattern;

@Service
public class GreetingService {

    private static final Pattern USER_ID = Pattern.compile("[0-9]{1,9}");

    private final JsonPlaceholderClient jsonPlaceholderClient;
    private final GreetingRepository greetingRepository;

    public GreetingService(JsonPlaceholderClient jsonPlaceholderClient, GreetingRepository greetingRepository) {
        this.jsonPlaceholderClient = jsonPlaceholderClient;
        this.greetingRepository = greetingRepository;
    }

    /** Greets the user by the name JSONPlaceholder has for the id, and records the greeting served. */
    public GreetingResponse greet(String userId) {
        if (userId == null || !USER_ID.matcher(userId).matches()) {
            throw new ValidationException("userId", "User id must be a positive integer");
        }

        var name = jsonPlaceholderClient.getUserName(userId)
                .orElseThrow(() -> new UnknownUserException(userId));

        greetingRepository.save(new Greeting(Long.parseLong(userId), name, Instant.now()));

        return new GreetingResponse("Hello, " + name + "!");
    }
}
