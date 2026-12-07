package com.mycompany.mygreeter.testkit.driver.adapter.external.tax;

import com.mycompany.mygreeter.testkit.driver.adapter.external.tax.client.TaxStubClient;
import com.mycompany.mygreeter.testkit.driver.adapter.external.tax.client.dtos.ExtGetCountryResponse;
import com.mycompany.mygreeter.testkit.driver.port.external.tax.dtos.ReturnsTaxRateRequest;
import com.mycompany.mygreeter.testkit.driver.port.external.tax.dtos.error.TaxErrorResponse;
import com.mycompany.mygreeter.testkit.common.Converter;
import com.mycompany.mygreeter.testkit.common.Result;

public class TaxStubDriver extends BaseTaxDriver<TaxStubClient> {
    public TaxStubDriver(String baseUrl) {
        super(new TaxStubClient(baseUrl));
    }

    @Override
    public void close() {
        client.removeStubs();
        super.close();
    }

    @Override
    public Result<Void, TaxErrorResponse> returnsTaxRate(ReturnsTaxRateRequest request) {
        var country = request.getCountry();
        var taxRate = Converter.toBigDecimal(request.getTaxRate());

        var response = ExtGetCountryResponse.builder()
                .id(country)
                .taxRate(taxRate)
                .countryName(country)
                .build();

        return client.configureGetCountry(country, response)
                .mapError(ext -> new TaxErrorResponse(ext.getMessage()));
    }
}
