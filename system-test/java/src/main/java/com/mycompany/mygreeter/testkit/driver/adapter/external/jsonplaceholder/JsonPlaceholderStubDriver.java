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
    public JsonPlaceholderStubDriver(String baseUrl) {
        super(new JsonPlaceholderStubClient(baseUrl));
    }

    @Override
    public void close() throws Exception {
        client.removeStubs();
        super.close();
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
        return client.configureUnavailable()
                .mapError(BaseJsonPlaceholderDriver::toError);
    }

    @Override
    public Result<Void, JsonPlaceholderErrorResponse> returnsSlow() {
        return client.configureSlow()
                .mapError(BaseJsonPlaceholderDriver::toError);
    }
}
