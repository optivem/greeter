package com.mycompany.mygreeter.systemtest.legacy.mod03.e2e;

import com.mycompany.mygreeter.systemtest.legacy.mod03.e2e.base.BaseE2eTest;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

class GreetUserPositiveUiTest extends BaseE2eTest {
    @Override
    protected void setMyGreeterClient() {
        setUpMyGreeterBrowser();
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

        myGreeterUiPage.navigate(getMyGreeterUiBaseUrl());
        myGreeterUiPage.locator("[aria-label=\"User Id\"]").fill("1");
        myGreeterUiPage.locator("[aria-label=\"Greet\"]").click();

        var notification = myGreeterUiPage.locator("[role='alert'].notification.success[data-notification-id]");
        notification.waitFor();
        assertThat(notification.textContent()).isEqualTo("Hello, " + name + "!");
    }
}
