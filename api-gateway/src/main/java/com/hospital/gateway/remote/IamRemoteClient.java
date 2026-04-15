package com.hospital.gateway.remote;

import com.hospital.gateway.config.ServiceUrlsProperties;
import com.hospital.gateway.remote.dto.LoginRequest;
import com.hospital.gateway.remote.dto.LoginResponse;
import com.hospital.gateway.remote.dto.RegisterRequest;
import com.hospital.gateway.remote.dto.UserRequest;
import com.hospital.gateway.remote.dto.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
public class IamRemoteClient {

    private final RestTemplate restTemplate;
    private final ServiceUrlsProperties serviceUrlsProperties;

    public LoginResponse login(LoginRequest request) {
        return restTemplate.postForObject(
                serviceUrlsProperties.getIamUrl() + "/api/v1/auth/login", request, LoginResponse.class);
    }

    public LoginResponse register(RegisterRequest request) {
        return restTemplate.postForObject(
                serviceUrlsProperties.getIamUrl() + "/api/v1/auth/register", request, LoginResponse.class);
    }

    public UserResponse createUser(UserRequest request, String bearerToken) {
        HttpHeaders headers = jsonAuthHeaders(bearerToken);
        HttpEntity<UserRequest> entity = new HttpEntity<>(request, headers);
        return restTemplate
                .exchange(
                        serviceUrlsProperties.getIamUrl() + "/api/v1/users",
                        HttpMethod.POST,
                        entity,
                        UserResponse.class)
                .getBody();
    }

    private HttpHeaders jsonAuthHeaders(String bearerToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setBearerAuth(bearerToken);
        return headers;
    }
}
