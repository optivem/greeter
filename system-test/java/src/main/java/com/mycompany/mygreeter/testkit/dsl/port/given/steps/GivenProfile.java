package com.mycompany.mygreeter.testkit.dsl.port.given.steps;

import com.mycompany.mygreeter.testkit.dsl.port.given.steps.base.GivenStep;

/** A saved profile; unset fields keep the defaults (Ana, Novak, Main St 1, 10115, Berlin, DE). */
public interface GivenProfile extends GivenStep {
    GivenProfile withFirstName(String firstName);

    GivenProfile withLastName(String lastName);

    GivenProfile withStreet(String street);

    GivenProfile withPostalCode(String postalCode);

    GivenProfile withCity(String city);

    GivenProfile withCountry(String country);
}
