package com.mycompany.mygreeter.testkit.dsl.core.usecase.external.jsonplaceholder.usecases;

import com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos.GetUserResponse;
import com.mycompany.mygreeter.testkit.dsl.core.shared.ResponseVerification;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;

import static org.assertj.core.api.Assertions.assertThat;

public class GetUserVerification extends ResponseVerification<GetUserResponse> {
    public GetUserVerification(GetUserResponse response, UseCaseContext context) {
        super(response, context);
    }

    public GetUserVerification userId(String expectedUserId) {
        assertThat(getResponse().getUserId())
                .withFailMessage("Expected user id to be '%s', but was '%s'", expectedUserId, getResponse().getUserId())
                .isEqualTo(expectedUserId);
        return this;
    }

    public GetUserVerification name(String expectedName) {
        assertThat(getResponse().getName())
                .withFailMessage("Expected user name to be '%s', but was '%s'", expectedName, getResponse().getName())
                .isEqualTo(expectedName);
        return this;
    }
}
