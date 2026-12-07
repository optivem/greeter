package com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder;

import com.mycompany.mygreeter.testkit.common.Converter;
import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.JsonPlaceholderStubClient;
import com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.dtos.ExtGetUserResponse;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.ReturnsUserNotFoundRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.ReturnsUserRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.error.JsonPlaceholderErrorResponse;

/**
 * Uses WireMock to stub JSONPlaceholder's answers, so tests run without the real service: deterministic users,
 * and an outage on demand.
 */
public class JsonPlaceholderStubDriver extends BaseJsonPlaceholderDriver<JsonPlaceholderStubClient> {
    /**
     * How long to wait once an outage (unavailable or slow) ends. The system's circuit breaker may have opened
     * during the outage; until its open time passes (100-500 ms on the stub stacks) it still turns calls away
     * with 503, so without the wait the outage would leak into the next test.
     */
    private static final long OUTAGE_RECOVERY_MILLISECONDS = 1_000;

    private boolean outage;

    public JsonPlaceholderStubDriver(String baseUrl) {
        super(new JsonPlaceholderStubClient(baseUrl));
    }

    @Override
    public void close() throws Exception {
        client.removeStubs();
        awaitRecoveryFromOutage();
        super.close();
    }

    private void awaitRecoveryFromOutage() throws InterruptedException {
        if (outage) {
            outage = false;
            Thread.sleep(OUTAGE_RECOVERY_MILLISECONDS);
        }
    }

    @Override
    public Result<Void, JsonPlaceholderErrorResponse> returnsUser(ReturnsUserRequest request) {
        var ext = ExtGetUserResponse.builder()
                .id(Converter.toLong(request.getUserId()))
                .name(request.getName())
                .build();

        return client.configureGetUser(ext)
                .mapError(BaseJsonPlaceholderDriver::toError);
    }

    @Override
    public Result<Void, JsonPlaceholderErrorResponse> returnsUserNotFound(ReturnsUserNotFoundRequest request) {
        return client.configureGetUserNotFound(request.getUserId())
                .mapError(BaseJsonPlaceholderDriver::toError);
    }

    @Override
    public Result<Void, JsonPlaceholderErrorResponse> returnsUnavailable() {
        outage = true;
        return client.configureUnavailable()
                .mapError(BaseJsonPlaceholderDriver::toError);
    }

    @Override
    public Result<Void, JsonPlaceholderErrorResponse> returnsSlow() {
        outage = true;
        return client.configureSlow()
                .mapError(BaseJsonPlaceholderDriver::toError);
    }
}
