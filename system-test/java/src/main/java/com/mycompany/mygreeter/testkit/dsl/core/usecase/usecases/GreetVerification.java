package com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases;

import com.mycompany.mygreeter.testkit.driver.port.dtos.GreetResponse;
import com.mycompany.mygreeter.testkit.dsl.core.shared.ResponseVerification;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;

import static org.assertj.core.api.Assertions.assertThat;

public class GreetVerification extends ResponseVerification<GreetResponse> {
    public GreetVerification(GreetResponse response, UseCaseContext context) {
        super(response, context);
    }

    public GreetVerification message(String expectedMessage) {
        var actualMessage = getResponse().getMessage();
        assertThat(actualMessage)
                .withFailMessage("Expected greeting to be '%s', but was '%s'", expectedMessage, actualMessage)
                .isEqualTo(expectedMessage);
        return this;
    }
}
