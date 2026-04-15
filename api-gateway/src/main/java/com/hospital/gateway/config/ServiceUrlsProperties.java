package com.hospital.gateway.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.services")
public class ServiceUrlsProperties {

    private String iamUrl = "http://localhost:9081";
    private String clinicalUrl = "http://localhost:9082";
    private String schedulingUrl = "http://localhost:9083";
}
