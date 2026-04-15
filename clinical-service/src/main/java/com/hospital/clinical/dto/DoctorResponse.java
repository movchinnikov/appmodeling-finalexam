package com.hospital.clinical.dto;

import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class DoctorResponse {
    UUID id;
    UUID hospitalId;
    String hospitalName;
    UUID iamUserId;
    String name;
    String mobile;
    String email;
    String address;
    String username;
    String specialization;
    String description;
}
