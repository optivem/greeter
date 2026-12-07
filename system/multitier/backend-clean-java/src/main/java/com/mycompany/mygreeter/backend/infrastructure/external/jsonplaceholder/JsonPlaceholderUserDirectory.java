package com.mycompany.mygreeter.backend.infrastructure.external.jsonplaceholder;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.mygreeter.backend.domain.gateways.UserDirectory;
import com.mycompany.mygreeter.backend.domain.gateways.UserDirectoryException;
import com.mycompany.mygreeter.backend.domain.values.UserId;
import com.mycompany.mygreeter.backend.domain.values.UserName;
import com.mycompany.mygreeter.backend.infrastructure.external.GatewayHttpClient;
import com.mycompany.mygreeter.backend.infrastructure.external.ResilienceSettings;
import io.micrometer.observation.ObservationRegistry;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

/** The user directory: JSONPlaceholder's {@code GET <base>/users/{id}}. */
@Service
public class JsonPlaceholderUserDirectory implements UserDirectory {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    private final String baseUrl;
    private final ObservationRegistry observationRegistry;
    private final GatewayHttpClient http;

    public JsonPlaceholderUserDirectory(String baseUrl) {
        this(baseUrl, ObservationRegistry.NOOP, ResilienceSettings.DEFAULTS);
    }

    @Autowired
    public JsonPlaceholderUserDirectory(
            @Value("${jsonplaceholder.url}") String baseUrl,
            ObservationRegistry observationRegistry,
            ResilienceSettings resilience) {
        this.baseUrl = baseUrl;
        this.observationRegistry = observationRegistry;
        this.http = new GatewayHttpClient("jsonplaceholder", resilience);
    }

    @Override
    public Optional<UserName> findName(UserId userId) {
        var url = baseUrl + "/users/" + userId;
        try {
            var response = http.get(url, observationRegistry);
            if (response.statusCode() == 404) {
                return Optional.empty();
            }
            if (response.statusCode() != 200) {
                throw new UserDirectoryException("JSONPlaceholder returned status " + response.statusCode()
                        + " for user " + userId + ". URL: " + url);
            }
            var user = OBJECT_MAPPER.readValue(response.body(), JsonPlaceholderUserResponse.class);
            if (user.name() == null || user.name().isBlank()) {
                throw new UserDirectoryException("JSONPlaceholder returned user " + userId
                        + " without a name. URL: " + url);
            }
            return Optional.of(new UserName(user.name()));
        } catch (UserDirectoryException e) {
            throw e;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw unavailable(userId, url, e);
        } catch (Exception e) {
            throw unavailable(userId, url, e);
        }
    }

    private static UserDirectoryException unavailable(UserId userId, String url, Exception e) {
        return new UserDirectoryException("Failed to fetch user " + userId + " from URL: " + url
                + ". Error: " + e.getClass().getSimpleName() + ": " + e.getMessage(), e);
    }
}
