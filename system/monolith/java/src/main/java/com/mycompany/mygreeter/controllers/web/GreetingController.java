package com.mycompany.mygreeter.controllers.web;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** The greeting page: a user id input and the result, which the page fetches from {@code /api/greetings/{userId}}. */
@Controller
public class GreetingController {

    @GetMapping({"/", "/greetings"})
    public String greeting() {
        return "greeting";
    }
}
