package com.mycompany.mygreeter.testkit.dsl.core.usecase.external.erp.usecases;

import com.mycompany.mygreeter.testkit.driver.port.external.erp.ErpDriver;
import com.mycompany.mygreeter.testkit.driver.port.external.erp.dtos.GetProductRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.erp.dtos.GetProductResponse;
import com.mycompany.mygreeter.testkit.dsl.core.usecase.external.erp.usecases.base.BaseErpUseCase;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseResult;
import com.mycompany.mygreeter.testkit.dsl.core.shared.UseCaseContext;
import com.mycompany.mygreeter.testkit.driver.port.dtos.error.SystemError;

public class GetProduct extends BaseErpUseCase<GetProductResponse, GetProductVerification> {
    private String skuParamAlias;

    public GetProduct(ErpDriver driver, UseCaseContext context) {
        super(driver, context);
    }

    public GetProduct sku(String skuParamAlias) {
        this.skuParamAlias = skuParamAlias;
        return this;
    }

    @Override
    public UseCaseResult<GetProductResponse, GetProductVerification> execute() {
        var sku = context.getParamValue(skuParamAlias);

        var request = GetProductRequest.builder()
                .sku(sku)
                .build();

        var result = driver.getProduct(request);

        return new UseCaseResult<>(result.mapError(e -> SystemError.of(e.getMessage())), context, GetProductVerification::new);
    }
}
