package com.mycompany.mygreeter.systemtest.legacy.mod03.e2e;

import com.mycompany.mygreeter.systemtest.legacy.mod03.e2e.base.BaseE2eTest;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import static org.assertj.core.api.Assertions.assertThat;

class GreetUserNegativeApiTest extends BaseE2eTest {
    @Override
    protected void setMyGreeterClient() {
        setUpMyGreeterHttpClient();
    }

    @Test
    void shouldRejectUserIdThatIsNotANumber() throws Exception {
        var request = HttpRequest.newBuilder()
                .uri(URI.create(getMyGreeterApiBaseUrl() + "/api/greetings/abc"))
                .GET()
                .build();

        var response = myGreeterApiHttpClient.send(request, HttpResponse.BodyHandlers.ofString());

        assertThat(response.statusCode()).isEqualTo(422);
        var errorBody = httpObjectMapper.readTree(response.body());
        assertThat(errorBody.get("detail").asText()).isEqualTo("The request contains one or more validation errors");
        var errors = errorBody.get("errors");
        assertThat(errors).isNotNull();
        assertThat(errors.isArray()).isTrue();
        var found = false;
        for (var error : errors) {
            if (error.get("field").asText().equals("userId")
                    && error.get("message").asText().equals("User id must be a positive integer")) {
                found = true;
                break;
            }
        }
        assertThat(found).isTrue();
    }
}
