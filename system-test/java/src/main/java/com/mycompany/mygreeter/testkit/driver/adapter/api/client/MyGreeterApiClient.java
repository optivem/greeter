package com.mycompany.mygreeter.testkit.driver.adapter.api.client;

import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.controllers.GreetingController;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.controllers.HealthController;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.dtos.errors.ProblemDetailResponse;
import com.mycompany.mygreeter.testkit.driver.adapter.shared.client.http.JsonHttpClient;

public class MyGreeterApiClient implements AutoCloseable {
    private final JsonHttpClient<ProblemDetailResponse> httpClient;
    private final HealthController healthController;
    private final GreetingController greetingController;

    public MyGreeterApiClient(String baseUrl) {
        this.httpClient = new JsonHttpClient<>(baseUrl, ProblemDetailResponse.class);
        this.healthController = new HealthController(httpClient);
        this.greetingController = new GreetingController(httpClient);
    }

    public HealthController health() {
        return healthController;
    }

    public GreetingController greetings() {
        return greetingController;
    }

    @Override
    public void close() {
        Closer.close(httpClient);
    }
}
