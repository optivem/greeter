package com.mycompany.mygreeter.backend.domain.gateways;

import com.mycompany.mygreeter.backend.domain.values.TaxRate;
import com.mycompany.mygreeter.backend.domain.values.Country;

import java.util.Optional;

public interface TaxGateway {

    Optional<TaxRate> getTaxDetails(Country country);
}
