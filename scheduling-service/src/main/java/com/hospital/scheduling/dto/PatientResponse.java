package com.hospital.scheduling.dto;

import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class PatientResponse {
    UUID id;
    UUID iamUserId;
    String name;
    String mobile;
    String email;
    String address;
    String username;
}
