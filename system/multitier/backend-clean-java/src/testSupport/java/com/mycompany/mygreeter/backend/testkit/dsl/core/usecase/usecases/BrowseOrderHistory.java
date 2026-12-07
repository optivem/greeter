package com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.usecases;

import com.mycompany.mygreeter.backend.usecases.queries.order.BrowseOrderHistoryResponse;
import com.mycompany.mygreeter.backend.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.backend.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.backend.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.usecases.base.BaseMyGreeterUseCase;
import java.util.Set;
import org.springframework.http.HttpStatus;

public class BrowseOrderHistory
        extends BaseMyGreeterUseCase<BrowseOrderHistoryResponse, BrowseOrderHistoryVerification> {

    public BrowseOrderHistory(MyGreeterDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    @Override
    public UseCaseResult<BrowseOrderHistoryResponse, BrowseOrderHistoryVerification> execute() {
        var response = driver.browseOrderHistory();

        return new UseCaseResult<>(
            response.getStatusCode(),
            HttpStatus.OK,
            Set.of(),
            response::getBody,
            null,
            BrowseOrderHistoryVerification::new);
    }
}
