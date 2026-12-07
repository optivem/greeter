package com.mycompany.mygreeter.testkit.driver.adapter.external.jsonplaceholder.client.dtos.error;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ExtJsonPlaceholderErrorResponse {
    private String message;
}
