package com.mycompany.mygreeter.backend.core.services.external;

import com.mycompany.mygreeter.backend.core.exceptions.JsonPlaceholderUnavailableException;
import com.sun.net.httpserver.HttpServer;
import io.micrometer.observation.ObservationRegistry;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Runs the client against a local HTTP server standing in for JSONPlaceholder. */
class JsonPlaceholderClientTest {

    private HttpServer server;
    private JsonPlaceholderClient client;

    @BeforeEach
    void startServer() throws IOException {
        server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
        reply("/users/1", 200, "{\"id\":1,\"name\":\"Leanne Graham\",\"username\":\"Bret\"}");
        reply("/users/9999", 404, "{}");
        reply("/users/500", 503, "{}");
        server.start();
        var baseUrl = "http://127.0.0.1:" + server.getAddress().getPort();
        client = new JsonPlaceholderClient(baseUrl, ObservationRegistry.NOOP, ResilienceSettings.DEFAULTS);
    }

    @AfterEach
    void stopServer() {
        server.stop(0);
    }

    @Test
    void readsTheUserName() {
        assertThat(client.getUserName("1")).contains("Leanne Graham");
    }

    @Test
    void reportsAnUnknownUserAsEmpty() {
        assertThat(client.getUserName("9999")).isEmpty();
    }

    @Test
    void reportsAnErrorStatusAsUnavailable() {
        assertThatThrownBy(() -> client.getUserName("500"))
            .isInstanceOf(JsonPlaceholderUnavailableException.class);
    }

    private void reply(String path, int status, String body) {
        server.createContext(path, exchange -> {
            var bytes = body.getBytes(StandardCharsets.UTF_8);
            exchange.getResponseHeaders().add("Content-Type", "application/json");
            exchange.sendResponseHeaders(status, bytes.length);
            try (var out = exchange.getResponseBody()) {
                out.write(bytes);
            }
        });
    }
}
