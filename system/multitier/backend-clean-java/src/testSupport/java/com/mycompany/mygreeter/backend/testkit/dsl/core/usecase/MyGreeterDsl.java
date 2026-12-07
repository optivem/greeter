package com.mycompany.mygreeter.backend.testkit.dsl.core.usecase;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.mygreeter.backend.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.backend.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.usecases.BrowseCoupons;
import com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.usecases.BrowseOrderHistory;
import com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.usecases.CancelOrder;
import com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.usecases.GoToMyGreeter;
import com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.usecases.PlaceOrder;
import com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.usecases.PublishCoupon;
import com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.usecases.ViewOrder;

public class MyGreeterDsl {

    private final MyGreeterDriver driver;
    private final ObjectMapper objectMapper;

    private final UseCaseContext context = new UseCaseContext();

    public MyGreeterDsl(MyGreeterDriver driver, ObjectMapper objectMapper) {
        this.driver = driver;
        this.objectMapper = objectMapper;
    }

    public GoToMyGreeter goToMyGreeter() {
        return new GoToMyGreeter(driver, context);
    }

    public PlaceOrder placeOrder() {
        return new PlaceOrder(driver, context, objectMapper);
    }

    public ViewOrder viewOrder() {
        return new ViewOrder(driver, context, objectMapper);
    }

    public CancelOrder cancelOrder() {
        return new CancelOrder(driver, context, objectMapper);
    }

    public BrowseOrderHistory browseOrderHistory() {
        return new BrowseOrderHistory(driver, context);
    }

    public PublishCoupon publishCoupon() {
        return new PublishCoupon(driver, context);
    }

    public BrowseCoupons browseCoupons() {
        return new BrowseCoupons(driver, context);
    }
}
