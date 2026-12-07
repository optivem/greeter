package com.mycompany.mygreeter.backend.core.dtos.external;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

/** The part of JSONPlaceholder's {@code GET /users/{id}} answer the greeting needs. */
@JsonIgnoreProperties(ignoreUnknown = true)
public record JsonPlaceholderUserResponse(Long id, String name) {
}
