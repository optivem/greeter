package com.mycompany.mygreeter.backend.presentation.controllers;

import com.mycompany.mygreeter.backend.presentation.UseCaseResponder;
import com.mycompany.mygreeter.backend.usecases.UseCase;
import com.mycompany.mygreeter.backend.usecases.commands.greeting.GreetUserRequest;
import com.mycompany.mygreeter.backend.usecases.commands.greeting.GreetUserResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class GreetingController {

    private final UseCase<GreetUserRequest, GreetUserResponse> greetUser;
    private final UseCaseResponder responder;

    public GreetingController(UseCase<GreetUserRequest, GreetUserResponse> greetUser, UseCaseResponder responder) {
        this.greetUser = greetUser;
        this.responder = responder;
    }

    @GetMapping("/api/greetings/{userId}")
    public ResponseEntity<Object> greet(@PathVariable String userId) {
        var result = greetUser.execute(new GreetUserRequest(userId));
        return responder.respond(result, ResponseEntity::ok);
    }
}
