package com.mycompany.mygreeter.testkit.dsl.core.scenario;

/**
 * Default values for Gherkin test steps.
 * These defaults are used when test data is not explicitly specified.
 */
public final class ScenarioDefaults {

    // User defaults: JSONPlaceholder's own first user, so the stub and the real JSONPlaceholder agree.
    public static final String DEFAULT_USER_ID = "1";
    public static final String DEFAULT_USER_NAME = "Leanne Graham";

    private ScenarioDefaults() {
        // Prevent instantiation
    }
}
