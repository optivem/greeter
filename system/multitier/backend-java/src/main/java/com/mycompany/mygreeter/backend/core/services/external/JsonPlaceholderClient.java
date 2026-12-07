package com.mycompany.mygreeter.backend.core.services.external;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.mygreeter.backend.core.dtos.external.JsonPlaceholderUserResponse;
import com.mycompany.mygreeter.backend.core.exceptions.JsonPlaceholderUnavailableException;
import io.micrometer.observation.ObservationRegistry;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Optional;

/** The user directory: JSONPlaceholder's {@code GET <base>/users/{id}}. */
@Service
public class JsonPlaceholderClient {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final String baseUrl;
    // Gives the outbound call a client span and a W3C traceparent header.
    private final ObservationRegistry observationRegistry;
    private final GatewayHttpClient http;

    public JsonPlaceholderClient(@Value("${jsonplaceholder.url}") String baseUrl,
                                 ObservationRegistry observationRegistry,
                                 ResilienceSettings resilience) {
        this.baseUrl = baseUrl;
        this.observationRegistry = observationRegistry;
        this.http = new GatewayHttpClient("jsonplaceholder", resilience);
    }

    /** The user's name, or empty when JSONPlaceholder reports there is no such user (404). */
    public Optional<String> getUserName(String userId) {
        var url = baseUrl + "/users/" + userId;

        try {
            var response = http.get(url, observationRegistry);

            if (response.statusCode() == 404) {
                return Optional.empty();
            }

            if (response.statusCode() != 200) {
                throw new JsonPlaceholderUnavailableException("JSONPlaceholder returned status "
                        + response.statusCode() + " for user " + userId + ". URL: " + url);
            }

            var user = OBJECT_MAPPER.readValue(response.body(), JsonPlaceholderUserResponse.class);
            if (user.name() == null || user.name().isBlank()) {
                throw new JsonPlaceholderUnavailableException("JSONPlaceholder returned user " + userId
                        + " without a name. URL: " + url);
            }
            return Optional.of(user.name());
        } catch (JsonPlaceholderUnavailableException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable(userId, url, e);
        } catch (Exception e) {
            throw unavailable(userId, url, e);
        }
    }

    private static JsonPlaceholderUnavailableException unavailable(String userId, String url, Exception e) {
        return new JsonPlaceholderUnavailableException("Failed to fetch user " + userId + " from URL: " + url
                + ". Error: " + e.getClass().getSimpleName() + ": " + e.getMessage(), e);
    }
}
