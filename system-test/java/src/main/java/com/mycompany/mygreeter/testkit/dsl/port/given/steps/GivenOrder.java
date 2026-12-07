package com.mycompany.mygreeter.testkit.dsl.port.given.steps;

import com.mycompany.mygreeter.testkit.dsl.port.given.steps.base.GivenStep;
import com.mycompany.mygreeter.testkit.common.domain.OrderStatus;

public interface GivenOrder extends GivenStep {
    GivenOrder withOrderNumber(String orderNumber);

    GivenOrder withSku(String sku);

    GivenOrder withQuantity(String quantity);

    GivenOrder withQuantity(int quantity);

    GivenOrder withCountry(String country);

    GivenOrder withCouponCode(String couponCode);

    GivenOrder withIdempotencyKey(String idempotencyKey);

    /**
     * The order is placed at this time (ISO-8601): the clock is set to it just before the order is placed. It mutates
     * the shared clock, so the scenario must run isolated.
     */
    GivenOrder placedAt(String orderTimestamp);

    GivenOrder withStatus(String status);

    GivenOrder withStatus(OrderStatus status);
}
