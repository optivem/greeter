package com.mycompany.mygreeter.backend.testkit.dsl.port.given.steps;

import com.mycompany.mygreeter.backend.testkit.dsl.port.given.steps.base.GivenStep;

public interface GivenCountry extends GivenStep {
    GivenCountry withCode(String country);

    GivenCountry withTaxRate(String taxRate);

    GivenCountry doesNotExist();
}
