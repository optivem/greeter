package com.mycompany.mygreeter.backend.component;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

import com.mycompany.mygreeter.backend.BaseComponentTest;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;

class GreetingComponentTest extends BaseComponentTest {

    @Test
    void greetsTheUserByName() {
        JSONPLACEHOLDER.stubFor(get(urlEqualTo("/users/1")).willReturn(aResponse().withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"id\":1,\"name\":\"Leanne Graham\"}")));

        var response = restTemplate.getForEntity("/api/greetings/1", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsEntry("message", "Hello, Leanne Graham!");
    }

    @Test
    void answersNotFoundForAnUnknownUser() {
        JSONPLACEHOLDER.stubFor(get(urlEqualTo("/users/9999")).willReturn(aResponse().withStatus(404).withBody("{}")));

        var response = restTemplate.getForEntity("/api/greetings/9999", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).containsEntry("detail", "User with id 9999 does not exist");
    }

    @Test
    void refusesAUserIdThatIsNotAPositiveInteger() {
        var response = restTemplate.getForEntity("/api/greetings/abc", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_CONTENT);
        assertThat(response.getBody()).containsKey("errors");
    }

    @Test
    void answersServiceUnavailableWhenTheUserDirectoryFails() {
        JSONPLACEHOLDER.stubFor(get(urlEqualTo("/users/3")).willReturn(aResponse().withStatus(500)));

        var response = restTemplate.getForEntity("/api/greetings/3", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.SERVICE_UNAVAILABLE);
        assertThat(response.getBody()).containsEntry("detail", "User information can't be retrieved right now");
    }

    @Test
    void healthIsUp() {
        var response = restTemplate.getForEntity("/health", Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
    }
}
