package com.mycompany.mygreeter.backend.usecases.commands.greeting;

import com.mycompany.mygreeter.backend.common.Result;
import com.mycompany.mygreeter.backend.domain.entities.Greeting;
import com.mycompany.mygreeter.backend.domain.gateways.UserDirectory;
import com.mycompany.mygreeter.backend.domain.repositories.GreetingRepository;
import com.mycompany.mygreeter.backend.domain.values.UserId;
import com.mycompany.mygreeter.backend.usecases.UseCase;
import com.mycompany.mygreeter.backend.usecases.UseCaseError;
import java.time.Instant;

/** Greets a user by the name the user directory has for the id, and records the greeting served. */
public class GreetUser implements UseCase<GreetUserRequest, GreetUserResponse> {

    private static final String USER_ENTITY = "User with id";

    private final UserDirectory userDirectory;
    private final GreetingRepository greetingRepository;

    public GreetUser(UserDirectory userDirectory, GreetingRepository greetingRepository) {
        this.userDirectory = userDirectory;
        this.greetingRepository = greetingRepository;
    }

    @Override
    public Result<GreetUserResponse, UseCaseError> execute(GreetUserRequest request) {
        var userId = UserId.parse(request.userId());
        var name = userDirectory.findName(userId);
        if (name.isEmpty()) {
            return Result.err(new UseCaseError.NotFound(USER_ENTITY, userId.toString()));
        }
        var greeting = new Greeting(userId, name.get(), Instant.now());
        greetingRepository.save(greeting);
        return Result.ok(new GreetUserResponse(greeting.message()));
    }
}
