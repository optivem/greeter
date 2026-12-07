package com.mycompany.mygreeter.backend.contract.external.jsonplaceholder;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static com.github.tomakehurst.wiremock.core.WireMockConfiguration.options;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.mycompany.mygreeter.backend.domain.gateways.UserDirectoryException;
import com.mycompany.mygreeter.backend.domain.values.UserId;
import com.mycompany.mygreeter.backend.infrastructure.external.ResilienceSettings;
import com.mycompany.mygreeter.backend.infrastructure.external.jsonplaceholder.JsonPlaceholderUserDirectory;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

// The adapter is the consumer of JSONPlaceholder's GET /users/{id}: this pins the shape it relies on
// (200 with a name, 404 for an unknown user, anything else is "unavailable") against a stand-in.
class JsonPlaceholderUserDirectoryStubContractTest {

    private static WireMockServer server;
    private JsonPlaceholderUserDirectory directory;

    @BeforeAll
    static void startServer() {
        server = new WireMockServer(options().dynamicPort());
        server.start();
    }

    @AfterAll
    static void stopServer() {
        server.stop();
    }

    @BeforeEach
    void setUp() {
        server.resetAll();
        directory = new JsonPlaceholderUserDirectory(server.baseUrl(), io.micrometer.observation.ObservationRegistry.NOOP,
            ResilienceSettings.DEFAULTS);
    }

    @Test
    void readsTheUserName() {
        server.stubFor(get(urlEqualTo("/users/1")).willReturn(aResponse().withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("{\"id\":1,\"name\":\"Leanne Graham\",\"username\":\"Bret\"}")));

        assertThat(directory.findName(new UserId(1))).hasValueSatisfying(name ->
            assertThat(name.value()).isEqualTo("Leanne Graham"));
    }

    @Test
    void reportsAnUnknownUserAsEmpty() {
        server.stubFor(get(urlEqualTo("/users/999")).willReturn(aResponse().withStatus(404).withBody("{}")));

        assertThat(directory.findName(new UserId(999))).isEmpty();
    }

    @Test
    void reportsAnErrorStatusAsUnavailable() {
        server.stubFor(get(urlEqualTo("/users/2")).willReturn(aResponse().withStatus(500)));

        assertThatThrownBy(() -> directory.findName(new UserId(2))).isInstanceOf(UserDirectoryException.class);
    }
}
