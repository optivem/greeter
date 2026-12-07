package com.mycompany.mygreeter.backend.domain.gateways;

import com.mycompany.mygreeter.backend.domain.values.Product;
import com.mycompany.mygreeter.backend.domain.values.Promotion;
import com.mycompany.mygreeter.backend.domain.values.Sku;

import java.util.Optional;

public interface ErpGateway {

    Optional<Product> getProductDetails(Sku sku);

    Promotion getPromotionDetails();
}
