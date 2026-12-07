package com.mycompany.mygreeter.systemtest.configuration;

import com.mycompany.mygreeter.testkit.dsl.port.ChannelMode;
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
    private final String taxBaseUrl;
    private final String keycloakBaseUrl;
    private final ExternalSystemMode externalSystemMode;
    private final ChannelMode channelMode;
}
