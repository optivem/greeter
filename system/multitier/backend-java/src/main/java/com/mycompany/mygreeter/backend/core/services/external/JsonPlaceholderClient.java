package com.mycompany.mygreeter.backend.core.services.external;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.mygreeter.backend.core.dtos.external.JsonPlaceholderUserResponse;
import com.mycompany.mygreeter.backend.core.exceptions.JsonPlaceholderUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Optional;

/** The user directory: JSONPlaceholder's {@code GET <base>/users/{id}}. */
@Service
public class JsonPlaceholderClient {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    // Plain timeouts, so a slow JSONPlaceholder cannot hang a request.
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(1);
    private static final Duration READ_TIMEOUT = Duration.ofSeconds(5);

    private final String baseUrl;
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(CONNECT_TIMEOUT).build();

    public JsonPlaceholderClient(@Value("${jsonplaceholder.url}") String baseUrl) {
        this.baseUrl = baseUrl;
    }

    /** The user's name, or empty when JSONPlaceholder reports there is no such user (404). */
    public Optional<String> getUserName(String userId) {
        var url = baseUrl + "/users/" + userId;

        try {
            var request = HttpRequest.newBuilder().uri(URI.create(url)).timeout(READ_TIMEOUT).GET().build();
            var response = http.send(request, HttpResponse.BodyHandlers.ofString());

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
