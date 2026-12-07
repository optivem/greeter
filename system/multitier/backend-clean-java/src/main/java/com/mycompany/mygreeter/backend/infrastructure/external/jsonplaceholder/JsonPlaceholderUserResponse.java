package com.mycompany.mygreeter.backend.infrastructure.external.jsonplaceholder;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** The part of JSONPlaceholder's {@code GET /users/{id}} answer the greeting needs. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record JsonPlaceholderUserResponse(Long id, String name) {
}
