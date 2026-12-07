package com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.usecases;

import com.mycompany.mygreeter.backend.core.dtos.BrowseCouponsResponse;
import com.mycompany.mygreeter.backend.testkit.driver.port.MyGreeterDriver;
import com.mycompany.mygreeter.backend.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.backend.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.backend.testkit.dsl.core.usecase.usecases.base.BaseMyGreeterUseCase;
import java.util.Set;
import org.springframework.http.HttpStatus;

/** {@code GET /api/coupons} — always {@code 200 OK}; there is no rejection path to state. */
public class BrowseCoupons extends BaseMyGreeterUseCase<BrowseCouponsResponse, BrowseCouponsVerification> {

    public BrowseCoupons(MyGreeterDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    @Override
    public UseCaseResult<BrowseCouponsResponse, BrowseCouponsVerification> execute() {
        var response = driver.browseCoupons();

        return new UseCaseResult<>(
            response.getStatusCode(),
            HttpStatus.OK,
            Set.of(),
            response::getBody,
            null,
            BrowseCouponsVerification::new);
    }
}
