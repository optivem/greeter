package com.mycompany.mygreeter.testkit.driver.port.external.tax;

import com.mycompany.mygreeter.testkit.driver.port.external.tax.dtos.GetTaxResponse;
import com.mycompany.mygreeter.testkit.driver.port.external.tax.dtos.ReturnsTaxRateRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.tax.dtos.error.TaxErrorResponse;
import com.mycompany.mygreeter.testkit.common.Result;

public interface TaxDriver extends AutoCloseable {
    Result<Void, TaxErrorResponse> goToTax();

    Result<GetTaxResponse, TaxErrorResponse> getTaxRate(String country);

    Result<Void, TaxErrorResponse> returnsTaxRate(ReturnsTaxRateRequest request);
}
