package com.hospital.iam.dto;

import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class LoginResponse {
    String accessToken;
    String tokenType;
    long expiresInMs;
    UUID userId;
    String email;
    String role;
}
