package com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.dtos;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/** The part of JSONPlaceholder's user the greeting needs; the real one carries an address, a company and more. */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExtGetUserResponse {
    private Long id;
    private String name;
}
