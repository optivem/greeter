package com.mycompany.mygreeter.testkit.driver.port.external.erp.dtos;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ReturnsProductsRequest {
    private List<ReturnsProductRequest> products;
}
