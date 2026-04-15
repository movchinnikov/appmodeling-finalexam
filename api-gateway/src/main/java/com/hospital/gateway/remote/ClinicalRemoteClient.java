package com.hospital.gateway.remote;

import com.hospital.gateway.config.ServiceUrlsProperties;
import com.hospital.gateway.remote.dto.DoctorRequest;
import com.hospital.gateway.remote.dto.DoctorResponse;
import com.hospital.gateway.remote.dto.HospitalResponse;
import com.hospital.gateway.remote.dto.ProcedureResponse;
import java.util.Arrays;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class ClinicalRemoteClient {

    private final RestTemplate restTemplate;
    private final ServiceUrlsProperties serviceUrlsProperties;

    public List<DoctorResponse> publicDoctors() {
        DoctorResponse[] arr =
                restTemplate.getForObject(
                        serviceUrlsProperties.getClinicalUrl() + "/api/v1/public/doctors", DoctorResponse[].class);
        return arr == null ? List.of() : Arrays.asList(arr);
    }

    public List<ProcedureResponse> publicProcedures() {
        ProcedureResponse[] arr =
                restTemplate.getForObject(
                        serviceUrlsProperties.getClinicalUrl() + "/api/v1/public/procedures",
                        ProcedureResponse[].class);
        return arr == null ? List.of() : Arrays.asList(arr);
    }

    public List<HospitalResponse> hospitals(String bearerToken) {
        HttpHeaders headers = authHeaders(bearerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return restTemplate
                .exchange(
                        serviceUrlsProperties.getClinicalUrl() + "/api/v1/hospitals",
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<List<HospitalResponse>>() {})
                .getBody();
    }

    public DoctorResponse createDoctor(DoctorRequest request, String bearerToken) {
        HttpHeaders headers = jsonAuthHeaders(bearerToken);
        HttpEntity<DoctorRequest> entity = new HttpEntity<>(request, headers);
        return restTemplate
                .exchange(
                        serviceUrlsProperties.getClinicalUrl() + "/api/v1/doctors",
                        HttpMethod.POST,
                        entity,
                        DoctorResponse.class)
                .getBody();
    }

    private HttpHeaders authHeaders(String bearerToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(bearerToken);
        return headers;
    }

    private HttpHeaders jsonAuthHeaders(String bearerToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(bearerToken);
        return headers;
    }
}
