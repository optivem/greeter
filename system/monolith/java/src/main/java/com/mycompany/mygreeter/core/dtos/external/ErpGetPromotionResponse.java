package com.mycompany.mygreeter.core.dtos.external;

import lombok.Data;
import java.math.BigDecimal;

@Data
public class ErpGetPromotionResponse {
    private boolean promotionActive;
    private BigDecimal discount;
}
