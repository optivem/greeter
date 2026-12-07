package com.mycompany.mygreeter.testkit.dsl.core.scenario;

import java.util.Map;
import java.util.function.Supplier;

public class ExecutionResultContext {
    private static final ExecutionResultContext EMPTY = new ExecutionResultContext(null, null);

    private final String orderNumber;
    private final String couponCode;
    /** The SKU of each order the operation placed, by order number, once looked up. */
    private Map<String, String> placedSkus;

    public ExecutionResultContext(String orderNumber, String couponCode) {
        this.orderNumber = orderNumber;
        this.couponCode = couponCode;
    }

    /** The SKU of each order the operation placed, by order number; looked up with {@code lookUp} the first time only. */
    public synchronized Map<String, String> placedSkus(Supplier<Map<String, String>> lookUp) {
        if (placedSkus == null) {
            placedSkus = lookUp.get();
        }
        return placedSkus;
    }

    public static ExecutionResultContext empty() {
        return EMPTY;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public String getCouponCode() {
        return couponCode;
    }
}
