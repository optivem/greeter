package com.mycompany.mygreeter.testkit.dsl.core.usecase;

import com.mycompany.mygreeter.testkit.dsl.port.ExternalSystemMode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Configuration {
    private final String myGreeterUiBaseUrl;
    private final String myGreeterApiBaseUrl;
    private final String erpBaseUrl;
    private final String clockBaseUrl;
    private final ExternalSystemMode externalSystemMode;
}
