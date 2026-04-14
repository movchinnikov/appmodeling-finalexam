package com.example.gateway.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
public class AuthResponse {
    private String token;
    private String role;

    @JsonCreator
    public AuthResponse(
            @JsonProperty("token") String token,
            @JsonProperty("role") String role) {
        this.token = token;
        this.role = role;
    }
}
