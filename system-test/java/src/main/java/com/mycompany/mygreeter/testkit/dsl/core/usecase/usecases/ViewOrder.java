package com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases;

import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewOrderRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.ViewOrderResponse;
import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.base.BaseMyGreeterUseCase;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;

public class ViewOrder extends BaseMyGreeterUseCase<ViewOrderResponse, ViewOrderVerification> {
    private String orderNumberResultAlias;
    private String whenAskedToSignIn;

    public ViewOrder(MyGreeterDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    public ViewOrder orderNumber(String orderNumberResultAlias) {
        this.orderNumberResultAlias = orderNumberResultAlias;
        return this;
    }

    /** A visitor asked to sign in signs in as the customer (UI only). */
    public ViewOrder signInWhenAsked() {
        this.whenAskedToSignIn = ViewOrderRequest.SIGN_IN;
        return this;
    }

    @Override
    public UseCaseResult<ViewOrderResponse, ViewOrderVerification> execute() {
        var orderNumber = context.getResultValue(orderNumberResultAlias);

        var request = ViewOrderRequest.builder().orderNumber(orderNumber).whenAskedToSignIn(whenAskedToSignIn).build();
        var result = driver.viewOrder(request);

        return new UseCaseResult<>(result, context, ViewOrderVerification::new);
    }
}



