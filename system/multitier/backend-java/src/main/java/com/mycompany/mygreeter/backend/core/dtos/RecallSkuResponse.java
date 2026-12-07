package com.mycompany.mygreeter.backend.core.dtos;

import lombok.Data;

@Data
public class RecallSkuResponse {
    private String sku;
    private int cancelledCount;
}
