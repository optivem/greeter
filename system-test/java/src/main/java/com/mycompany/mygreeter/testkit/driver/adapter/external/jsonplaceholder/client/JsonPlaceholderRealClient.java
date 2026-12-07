package com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client;

import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.dtos.error.ExtJsonPlaceholderErrorResponse;

/** The public JSONPlaceholder test instance (https://jsonplaceholder.typicode.com): read-only, its users are fixed. */
public class JsonPlaceholderRealClient extends BaseJsonPlaceholderClient {
    private static final String HEALTH_PROBE_ENDPOINT = "/users/1";

    public JsonPlaceholderRealClient(String baseUrl) {
        super(baseUrl);
    }

    @Override
    public Result<Void, ExtJsonPlaceholderErrorResponse> checkHealth() {
        return httpClient.get(HEALTH_PROBE_ENDPOINT);
    }
}
