package com.mycompany.mygreeter.testkit.dsl.core.usecase.external.erp.usecases;

import com.mycompany.mygreeter.testkit.driver.port.external.erp.ErpDriver;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.erp.usecases.base.BaseErpUseCase;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.dsl.core.shared.VoidVerification;
import com.mycompany.mygreeter.testkit.driver.port.dtos.error.SystemError;

/** Takes the ERP down: every ERP API call fails, so the system cannot retrieve product information. */
public class ReturnsUnavailable extends BaseErpUseCase<Void, VoidVerification> {
    public ReturnsUnavailable(ErpDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    @Override
    public UseCaseResult<Void, VoidVerification> execute() {
        var result = driver.returnsUnavailable();

        return new UseCaseResult<>(result.mapError(e -> SystemError.of(e.getMessage())), context, VoidVerification::new);
    }
}
