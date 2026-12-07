package com.mycompany.mygreeter.backend.api.controller;

import com.mycompany.mygreeter.backend.core.dtos.GreetingResponse;
import com.mycompany.mygreeter.backend.core.services.GreetingService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Greeting is public: every route is reachable. */
@RestController
@RequestMapping("/api/greetings")
public class GreetingApiController {

    private final GreetingService greetingService;

    public GreetingApiController(GreetingService greetingService) {
        this.greetingService = greetingService;
    }

    @GetMapping("/{userId}")
    public GreetingResponse greet(@PathVariable String userId) {
        return greetingService.greet(userId);
    }
}
