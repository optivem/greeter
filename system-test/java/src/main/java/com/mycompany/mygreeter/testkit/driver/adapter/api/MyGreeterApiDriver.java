package com.mycompany.mygreeter.testkit.driver.adapter.api;

import com.mycompany.mygreeter.testkit.common.Closer;
import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.MyGreeterApiClient;
import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GoToMyGreeterRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GoToMyGreeterResponse;
// optivem-sample:begin
import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetResponse;
// optivem-sample:end
import com.mycompany.mygreeter.testkit.driver.port.dtos.error.SystemError;

public class MyGreeterApiDriver implements MyGreeterDriver {
    private final MyGreeterApiClient apiClient;

    public MyGreeterApiDriver(String baseUrl) {
        this.apiClient = new MyGreeterApiClient(baseUrl);
    }

    @Override
    public void close() {
        Closer.close(apiClient);
    }

    @Override
    public Result<GoToMyGreeterResponse, SystemError> goToMyGreeter(GoToMyGreeterRequest request) {
        return apiClient.health().checkReadiness()
                .mapError(SystemErrorMapper::from)
                .map(value -> GoToMyGreeterResponse.builder().build());
    }

    // optivem-sample:begin
    @Override
    public Result<GreetResponse, SystemError> greet(GreetRequest request) {
        return apiClient.greetings().greet(request.getUserId()).mapError(SystemErrorMapper::from);
    }
    // optivem-sample:end
}
