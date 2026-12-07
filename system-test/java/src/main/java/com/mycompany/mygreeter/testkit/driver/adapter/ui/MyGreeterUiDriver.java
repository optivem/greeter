package com.mycompany.mygreeter.testkit.driver.adapter.ui;

import com.microsoft.playwright.Browser;
import com.mycompany.mygreeter.testkit.common.Result;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.MyGreeterUiClient;
import com.mycompany.mygreeter.testkit.driver.adapter.ui.client.pages.GreetingPage;
import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GoToMyGreeterRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GoToMyGreeterResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetResponse;
import com.mycompany.mygreeter.testkit.driver.port.dtos.error.SystemError;

import static com.mycompany.mygreeter.testkit.dsl.core.usecase.commons.SystemResults.failure;
import static com.mycompany.mygreeter.testkit.dsl.core.usecase.commons.SystemResults.success;

public class MyGreeterUiDriver implements MyGreeterDriver {
    private final MyGreeterUiClient client;

    private GreetingPage greetingPage;

    public MyGreeterUiDriver(String baseUrl, Browser browser) {
        this.client = new MyGreeterUiClient(baseUrl, browser);
    }

    @Override
    public void close() {
        client.close();
    }

    @Override
    public Result<GoToMyGreeterResponse, SystemError> goToMyGreeter(GoToMyGreeterRequest request) {
        greetingPage = client.openGreetingPage();

        if (!client.isStatusOk() || !client.isPageLoaded()) {
            return failure("Failed to load greeting page");
        }

        return success(GoToMyGreeterResponse.builder().build());
    }

    @Override
    public Result<GreetResponse, SystemError> greet(GreetRequest request) {
        greetingPage = client.openGreetingPage();

        greetingPage.inputUserId(request.getUserId());
        greetingPage.clickGreet();

        return greetingPage.getResult()
                .map(message -> GreetResponse.builder().message(message).build());
    }
}
