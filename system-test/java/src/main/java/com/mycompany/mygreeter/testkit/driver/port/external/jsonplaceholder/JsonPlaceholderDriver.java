package com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder;

import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.GetUserRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.GetUserResponse;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.ReturnsUserNotFoundRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.ReturnsUserRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.error.JsonPlaceholderErrorResponse;

public interface JsonPlaceholderDriver extends AutoCloseable {
    Result<Void, JsonPlaceholderErrorResponse> goToJsonPlaceholder();

    Result<GetUserResponse, JsonPlaceholderErrorResponse> getUser(GetUserRequest request);

    /** Makes the user with this id exist with this name. A real JSONPlaceholder has its own users, so this does nothing there. */
    Result<Void, JsonPlaceholderErrorResponse> returnsUser(ReturnsUserRequest request);

    /** Makes the user with this id unknown (404). A real JSONPlaceholder cannot be configured, so this does nothing there. */
    Result<Void, JsonPlaceholderErrorResponse> returnsUserNotFound(ReturnsUserNotFoundRequest request);

    /** Makes every JSONPlaceholder call fail with 503, whatever users are staged. Stub only. */
    Result<Void, JsonPlaceholderErrorResponse> returnsUnavailable();

    /** Makes every JSONPlaceholder call answer only after the system's outbound timeout. Stub only. */
    Result<Void, JsonPlaceholderErrorResponse> returnsSlow();
}
