package com.hospital.scheduling.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app.clinical")
public class ClinicalProperties {

    /** Base URL for clinical-service (e.g. http://localhost:9082). */
    private String baseUrl = "http://localhost:9082";
}
