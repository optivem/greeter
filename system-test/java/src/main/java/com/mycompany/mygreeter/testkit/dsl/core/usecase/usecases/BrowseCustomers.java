package com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases;

import com.mycompany.mygreeter.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.testkit.driver.port.dtos.BrowseCustomersRequest;
import com.mycompany.mygreeter.testkit.driver.port.dtos.BrowseCustomersResponse;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.usecases.base.BaseMyGreeterUseCase;

public class BrowseCustomers extends BaseMyGreeterUseCase<BrowseCustomersResponse, BrowseCustomersVerification> {
    public BrowseCustomers(MyGreeterDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    @Override
    public UseCaseResult<BrowseCustomersResponse, BrowseCustomersVerification> execute() {
        var result = driver.browseCustomers(BrowseCustomersRequest.builder().build());
        return new UseCaseResult<>(result, context, BrowseCustomersVerification::new);
    }
}
