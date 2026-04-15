package com.hospital.scheduling.integration;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.hospital.scheduling.config.ClinicalProperties;
import java.util.UUID;
import lombok.Data;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
public class ClinicalDoctorClient {

    private final RestTemplate restTemplate;
    private final ClinicalProperties clinicalProperties;

    public ClinicalDoctorClient(RestTemplate restTemplate, ClinicalProperties clinicalProperties) {
        this.restTemplate = restTemplate;
        this.clinicalProperties = clinicalProperties;
    }

    public UUID resolveDoctorId(UUID iamUserId, String authorizationHeader) {
        String url =
                clinicalProperties.getBaseUrl()
                        + "/api/v1/doctors/by-iam/"
                        + iamUserId;
        HttpHeaders headers = new HttpHeaders();
        if (authorizationHeader != null) {
            headers.set(HttpHeaders.AUTHORIZATION, authorizationHeader);
        }
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ResponseEntity<DoctorRef> response =
                restTemplate.exchange(url, HttpMethod.GET, entity, DoctorRef.class);
        DoctorRef body = response.getBody();
        if (body == null || body.getId() == null) {
            throw new IllegalStateException("Clinical service returned empty doctor");
        }
        return body.getId();
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DoctorRef {
        private UUID id;
    }
}
