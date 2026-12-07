package com.mycompany.mygreeter.testkit.driver.port.external.jsonplaceholder.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class GetUserResponse {
    private String userId;
    private String name;
}
