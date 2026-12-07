package com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases;

import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.base.BaseMyGreeterUseCase;
import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.port.dtos.BrowseCouponsRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.BrowseCouponsResponse;

public class BrowseCoupons extends BaseMyGreeterUseCase<BrowseCouponsResponse, BrowseCouponsVerification> {
    private String page;
    private String size;

    public BrowseCoupons(MyGreeterDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    public BrowseCoupons page(String page) {
        this.page = page;
        return this;
    }

    public BrowseCoupons size(String size) {
        this.size = size;
        return this;
    }

    @Override
    public UseCaseResult<BrowseCouponsResponse, BrowseCouponsVerification> execute() {
        var request = BrowseCouponsRequest.builder().page(page).size(size).build();
        var result = driver.browseCoupons(request);
        return new UseCaseResult<>(result, context, BrowseCouponsVerification::new);
    }
}
