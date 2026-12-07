package com.mycompany.mygreeter.testkit.driver.adapter.api.client;

/** Who the API client calls as, short of a given user ({@link MyGreeterApiClient#asUser}). */
public enum ApiIdentity {
    /** Call without any Authorization header. */
    ANONYMOUS,
    /** The shared test customer customer1. */
    CUSTOMER
}
