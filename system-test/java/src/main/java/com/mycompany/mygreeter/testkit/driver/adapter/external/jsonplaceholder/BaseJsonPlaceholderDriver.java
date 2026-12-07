package com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder;

import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.BaseJsonPlaceholderClient;
import com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.dtos.ExtGetUserResponse;
import com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.dtos.error.ExtJsonPlaceholderErrorResponse;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.JsonPlaceholderDriver;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.GetUserRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.GetUserResponse;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.error.JsonPlaceholderErrorResponse;

public abstract class BaseJsonPlaceholderDriver<C extends BaseJsonPlaceholderClient> implements JsonPlaceholderDriver {
    protected final C client;

    protected BaseJsonPlaceholderDriver(C client) {
        this.client = client;
    }

    @Override
    public void close() throws Exception {
        Closer.close(client);
    }

    @Override
    public Result<Void, JsonPlaceholderErrorResponse> goToJsonPlaceholder() {
        return client.checkHealth()
                .mapError(BaseJsonPlaceholderDriver::toError);
    }

    @Override
    public Result<GetUserResponse, JsonPlaceholderErrorResponse> getUser(GetUserRequest request) {
        return client.getUser(request.getUserId())
                .map(BaseJsonPlaceholderDriver::toGetUserResponse)
                .mapError(BaseJsonPlaceholderDriver::toError);
    }

    protected static JsonPlaceholderErrorResponse toError(ExtJsonPlaceholderErrorResponse ext) {
        return new JsonPlaceholderErrorResponse(ext.getMessage());
    }

    private static GetUserResponse toGetUserResponse(ExtGetUserResponse ext) {
        return GetUserResponse.builder()
                .userId(String.valueOf(ext.getId()))
                .name(ext.getName())
                .build();
    }
}
