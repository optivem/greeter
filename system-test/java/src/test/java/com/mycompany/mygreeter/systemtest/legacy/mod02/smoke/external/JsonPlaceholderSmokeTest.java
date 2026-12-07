package com.mycompany.mygreeter.systemtest.legacy.mod02.smoke.external;

import com.mycompany.mygreeter.systemtest.legacy.mod02.base.BaseRawTest;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

class JsonPlaceholderSmokeTest extends BaseRawTest {
    // The real JSONPlaceholder has no health endpoint, so it is probed through its first user.
    private static final String HEALTH_PROBE_ENDPOINT = "/users/1";

    @BeforeEach
    void setUp() {
        setUpExternalHttpClients();
    }

    @Test
    void shouldBeAbleToGoToJsonPlaceholder() throws Exception {
        var uri = URI.create(getJsonPlaceholderBaseUrl() + HEALTH_PROBE_ENDPOINT);
        var request = HttpRequest.newBuilder()
                .uri(uri)
                .GET()
                .build();

        var response = jsonPlaceholderHttpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(200);
    }
}
