package com.mycompany.mygreeter.testkit.driver.adapter.api.client;

import com.mycompany.mygreeter.testkit.driver.adapter.api.client.controllers.CouponController;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.controllers.HealthController;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.controllers.OrderController;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.controllers.ProductController;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.controllers.ProfileController;
import com.mycompany.mygreeter.testkit.driver.adapter.api.client.dtos.errors.ProblemDetailResponse;
import com.mycompany.mygreeter.testkit.driver.adapter.shared.client.http.JsonHttpClient;
import com.mycompany.mygreeter.testkit.common.Closer;

public class MyGreeterApiClient implements AutoCloseable {
    private final JsonHttpClient<ProblemDetailResponse> httpClient;
    private final HealthController healthController;
    private final OrderController orderController;
    private final CouponController couponController;
    private final ProfileController profileController;
    private final ProductController productController;

    public MyGreeterApiClient(String baseUrl) {
        this.httpClient = new JsonHttpClient<>(baseUrl, ProblemDetailResponse.class);
        this.healthController = new HealthController(httpClient);
        this.orderController = new OrderController(httpClient);
        this.couponController = new CouponController(httpClient);
        this.profileController = new ProfileController(httpClient);
        this.productController = new ProductController(httpClient);
    }

    public HealthController health() {
        return healthController;
    }

    public OrderController orders() {
        return orderController;
    }

    public CouponController coupons() {
        return couponController;
    }

    public ProfileController profile() {
        return profileController;
    }

    public ProductController products() {
        return productController;
    }

    @Override
    public void close() {
        Closer.close(httpClient);
    }
}
