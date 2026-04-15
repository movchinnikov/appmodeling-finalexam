package com.hospital.gateway.remote;

import com.hospital.gateway.config.ServiceUrlsProperties;
import com.hospital.gateway.remote.dto.AppointmentRequest;
import com.hospital.gateway.remote.dto.AppointmentResponse;
import com.hospital.gateway.remote.dto.DoctorResponse;
import com.hospital.gateway.remote.dto.PatientResponse;
import com.hospital.gateway.remote.dto.ProcedureResponse;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class SchedulingRemoteClient {

    private final RestTemplate restTemplate;
    private final ServiceUrlsProperties serviceUrlsProperties;

    public List<AppointmentResponse> listAppointments(String bearerToken) {
        HttpHeaders headers = authHeaders(bearerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return restTemplate
                .exchange(
                        serviceUrlsProperties.getSchedulingUrl() + "/api/v1/appointments",
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<List<AppointmentResponse>>() {})
                .getBody();
    }

    public List<PatientResponse> listPatients(String bearerToken) {
        HttpHeaders headers = authHeaders(bearerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return restTemplate
                .exchange(
                        serviceUrlsProperties.getSchedulingUrl() + "/api/v1/patients",
                        HttpMethod.GET,
                        entity,
                        new ParameterizedTypeReference<List<PatientResponse>>() {})
                .getBody();
    }

    public AppointmentResponse createAppointment(AppointmentRequest request, String bearerToken) {
        HttpHeaders headers = jsonAuthHeaders(bearerToken);
        HttpEntity<AppointmentRequest> entity = new HttpEntity<>(request, headers);
        return restTemplate
                .exchange(
                        serviceUrlsProperties.getSchedulingUrl() + "/api/v1/appointments",
                        HttpMethod.POST,
                        entity,
                        AppointmentResponse.class)
                .getBody();
    }

    public PatientResponse patientMe(String bearerToken) {
        HttpHeaders headers = authHeaders(bearerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        return restTemplate
                .exchange(
                        serviceUrlsProperties.getSchedulingUrl() + "/api/v1/patients/me",
                        HttpMethod.GET,
                        entity,
                        PatientResponse.class)
                .getBody();
    }

    /** Used to resolve patient display name for doctor appointment tables when list cache misses. */
    public PatientResponse getPatient(UUID id, String bearerToken) {
        HttpHeaders headers = authHeaders(bearerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        try {
            return restTemplate
                    .exchange(
                            serviceUrlsProperties.getSchedulingUrl() + "/api/v1/patients/" + id,
                            HttpMethod.GET,
                            entity,
                            PatientResponse.class)
                    .getBody();
        } catch (RestClientException e) {
            return null;
        }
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

    public List<DoctorResponse> listDoctorsForBooking(String bearerToken) {
        HttpHeaders headers = authHeaders(bearerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        DoctorResponse[] arr =
                restTemplate
                        .exchange(
                                serviceUrlsProperties.getClinicalUrl() + "/api/v1/doctors",
                                HttpMethod.GET,
                                entity,
                                DoctorResponse[].class)
                        .getBody();
        return arr == null ? List.of() : Arrays.asList(arr);
    }

    public List<ProcedureResponse> listProceduresForBooking(String bearerToken) {
        HttpHeaders headers = authHeaders(bearerToken);
        HttpEntity<Void> entity = new HttpEntity<>(headers);
        ProcedureResponse[] arr =
                restTemplate
                        .exchange(
                                serviceUrlsProperties.getClinicalUrl() + "/api/v1/procedures",
                                HttpMethod.GET,
                                entity,
                                ProcedureResponse[].class)
                        .getBody();
        return arr == null ? List.of() : Arrays.asList(arr);
    }
}
