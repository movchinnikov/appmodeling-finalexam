package com.hospital.gateway.remote.dto;

import java.util.UUID;
import lombok.Data;

@Data
public class LoginResponse {

    private String accessToken;
    private String tokenType;
    private long expiresInMs;
    private UUID userId;
    private String email;
    private String role;
}
