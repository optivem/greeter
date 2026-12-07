package com.mycompany.mygreeter.systemtest.legacy.mod03.e2e;

import com.mycompany.mygreeter.systemtest.legacy.mod03.e2e.base.BaseE2eTest;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

class GreetUserPositiveApiTest extends BaseE2eTest {
    @Override
    protected void setMyGreeterClient() {
        setUpMyGreeterHttpClient();
    }

    @Test
    void shouldGreetUser() throws Exception {
        var getUserRequest = HttpRequest.newBuilder()
                .uri(URI.create(getJsonPlaceholderBaseUrl() + "/users/1"))
                .GET()
                .build();
        var getUserResponse = jsonPlaceholderHttpClient.send(getUserRequest, HttpResponse.BodyHandlers.ofString());
        assertThat(getUserResponse.statusCode()).isEqualTo(200);
        var name = httpObjectMapper.readTree(getUserResponse.body()).get("name").asText();

        var greetRequest = HttpRequest.newBuilder()
                .uri(URI.create(getMyGreeterApiBaseUrl() + "/api/greetings/1"))
                .GET()
                .build();
        var greetResponse = myGreeterApiHttpClient.send(greetRequest, HttpResponse.BodyHandlers.ofString());

        assertThat(greetResponse.statusCode()).isEqualTo(200);
        var greeting = httpObjectMapper.readTree(greetResponse.body());
        assertThat(greeting.get("message").asText()).isEqualTo("Hello, " + name + "!");
    }
}
