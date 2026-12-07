package com.mycompany.mygreeter.testkit.driver.adapter.api.client.controllers;

import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.dtos.errors.ProblemDetailResponse;
import com.mycompany.mygreeter.testkit.driver.adapter.shared.client.http.JsonHttpClient;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetResponse;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class GreetingController {
    private static final String ENDPOINT = "/api/greetings";

    private final JsonHttpClient<ProblemDetailResponse> httpClient;

    public GreetingController(JsonHttpClient<ProblemDetailResponse> httpClient) {
        this.httpClient = httpClient;
    }

    public Result<GreetResponse, ProblemDetailResponse> greet(String userId) {
        var encodedUserId = URLEncoder.encode(userId == null ? "" : userId, StandardCharsets.UTF_8).replace("+", "%20");
        return httpClient.get(ENDPOINT + "/" + encodedUserId, GreetResponse.class);
    }
}
