package com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client;

import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.dtos.ExtGetUserResponse;
import com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.dtos.error.ExtJsonPlaceholderErrorResponse;
import com.mycompany.mygreeter.testkit.driver.adapter.shared.client.http.JsonHttpClient;

public abstract class BaseJsonPlaceholderClient implements AutoCloseable {
    private static final String USERS_ENDPOINT = "/users";

    protected final JsonHttpClient<ExtJsonPlaceholderErrorResponse> httpClient;

    protected BaseJsonPlaceholderClient(String baseUrl) {
        this.httpClient = new JsonHttpClient<>(baseUrl, ExtJsonPlaceholderErrorResponse.class);
    }

    @Override
    public void close() {
        Closer.close(httpClient);
    }

    /** The stub has a health endpoint of its own; the real JSONPlaceholder has none, so it is probed through a user. */
    public abstract Result<Void, ExtJsonPlaceholderErrorResponse> checkHealth();

    public Result<ExtGetUserResponse, ExtJsonPlaceholderErrorResponse> getUser(String userId) {
        return httpClient.get(USERS_ENDPOINT + "/" + userId, ExtGetUserResponse.class);
    }
}
