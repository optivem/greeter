package com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client;

import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.dtos.ExtGetUserResponse;
import com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.dtos.error.ExtJsonPlaceholderErrorResponse;
import com.mycompany.mygreeter.testkit.driver.adapter.shared.client.http.HttpStatus;
import com.mycompany.mygreeter.testkit.driver.adapter.shared.client.wiremock.JsonWireMockClient;

public class JsonPlaceholderStubClient extends BaseJsonPlaceholderClient {
    private static final String HEALTH_ENDPOINT = "/health";
    private static final String STUB_USERS_ENDPOINT = "/jsonplaceholder/users";
    private static final String STUB_API_PATTERN = "/jsonplaceholder/users/.*";
    private static final int OUTAGE_PRIORITY = 1;
    private static final String UNAVAILABLE_MESSAGE = "JSONPlaceholder is unavailable";
    /**
     * Far past the system's 2s outbound read timeout, so every attempt times out; also longer than all
     * retries together take, so a system without a timeout would be caught by a fail-fast assertion.
     */
    private static final int SLOW_RESPONSE_DELAY_MILLISECONDS = 20_000;

    private final JsonWireMockClient wireMockClient;

    public JsonPlaceholderStubClient(String baseUrl) {
        super(baseUrl);
        this.wireMockClient = new JsonWireMockClient(baseUrl);
    }

    @Override
    public Result<Void, ExtJsonPlaceholderErrorResponse> checkHealth() {
        return httpClient.get(HEALTH_ENDPOINT);
    }

    public Result<Void, ExtJsonPlaceholderErrorResponse> configureGetUser(ExtGetUserResponse response) {
        return wireMockClient.stubGet(STUB_USERS_ENDPOINT + "/" + response.getId(), HttpStatus.OK, response)
                .mapError(ExtJsonPlaceholderErrorResponse::new);
    }

    /** Asking for this user answers 404; the newest stub wins over the user stubbed before. */
    public Result<Void, ExtJsonPlaceholderErrorResponse> configureGetUserNotFound(String userId) {
        return wireMockClient.stubGet(STUB_USERS_ENDPOINT + "/" + userId, HttpStatus.NOT_FOUND)
                .mapError(ExtJsonPlaceholderErrorResponse::new);
    }

    /**
     * Every user call answers 503 with a JSON error, outranking any user stubs. The body lets a test calling
     * JSONPlaceholder directly read the outage as its error, not as a bodyless platform error page.
     */
    public Result<Void, ExtJsonPlaceholderErrorResponse> configureUnavailable() {
        return wireMockClient.stubGetMatchingWithBody(STUB_API_PATTERN, HttpStatus.SERVICE_UNAVAILABLE, OUTAGE_PRIORITY,
                        new ExtJsonPlaceholderErrorResponse(UNAVAILABLE_MESSAGE))
                .mapError(ExtJsonPlaceholderErrorResponse::new);
    }

    /** Every user call answers only after a delay past the system's timeout, outranking any user stubs. */
    public Result<Void, ExtJsonPlaceholderErrorResponse> configureSlow() {
        return wireMockClient.stubGetMatchingWithDelay(STUB_API_PATTERN, HttpStatus.OK, SLOW_RESPONSE_DELAY_MILLISECONDS, OUTAGE_PRIORITY)
                .mapError(ExtJsonPlaceholderErrorResponse::new);
    }

    public void removeStubs() {
        wireMockClient.removeStubs();
    }
}
