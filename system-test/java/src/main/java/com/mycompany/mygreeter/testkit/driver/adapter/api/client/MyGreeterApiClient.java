package com.mycompany.mygreeter.testkit.driver.adapter.api.client;

import com.mycompany.mygreeter.testkit.common.Closer;
// optivem-sample:begin
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.controllers.GreetingController;
// optivem-sample:end
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.controllers.HealthController;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.dtos.errors.ProblemDetailResponse;
import com.mycompany.mygreeter.testkit.driver.adapter.shared.client.http.JsonHttpClient;

public class MyGreeterApiClient implements AutoCloseable {
    private final JsonHttpClient<ProblemDetailResponse> httpClient;
    private final HealthController healthController;
    // optivem-sample:begin
    private final GreetingController greetingController;
    // optivem-sample:end

    public MyGreeterApiClient(String baseUrl) {
        this.httpClient = new JsonHttpClient<>(baseUrl, ProblemDetailResponse.class);
        this.healthController = new HealthController(httpClient);
        // optivem-sample:begin
        this.greetingController = new GreetingController(httpClient);
        // optivem-sample:end
    }

    public HealthController health() {
        return healthController;
    }

    // optivem-sample:begin
    public GreetingController greetings() {
        return greetingController;
    }
    // optivem-sample:end

    @Override
    public void close() {
        Closer.close(httpClient);
    }
}
