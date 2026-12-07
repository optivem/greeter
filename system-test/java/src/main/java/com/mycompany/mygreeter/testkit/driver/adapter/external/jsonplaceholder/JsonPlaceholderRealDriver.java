package com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder;

import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.JsonPlaceholderRealClient;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.ReturnsUserNotFoundRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.ReturnsUserRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.error.JsonPlaceholderErrorResponse;

public class JsonPlaceholderRealDriver extends BaseJsonPlaceholderDriver<JsonPlaceholderRealClient> {
    public JsonPlaceholderRealDriver(String baseUrl) {
        super(new JsonPlaceholderRealClient(baseUrl));
    }

    @Override
    public Result<Void, JsonPlaceholderErrorResponse> returnsUser(ReturnsUserRequest request) {
        // No-op because the real JSONPlaceholder cannot be configured: it has its own fixed users
        return Result.success();
    }

    @Override
    public Result<Void, JsonPlaceholderErrorResponse> returnsUserNotFound(ReturnsUserNotFoundRequest request) {
        // No-op because the real JSONPlaceholder cannot be configured
        return Result.success();
    }

    @Override
    public Result<Void, JsonPlaceholderErrorResponse> returnsUnavailable() {
        throw new UnsupportedOperationException("The real JSONPlaceholder cannot be taken down; run this scenario against the stub only");
    }

    @Override
    public Result<Void, JsonPlaceholderErrorResponse> returnsSlow() {
        throw new UnsupportedOperationException("The real JSONPlaceholder cannot be made slow; run this scenario against the stub only");
    }
}
