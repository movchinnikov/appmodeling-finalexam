package com.hospital.iam.dto;

import java.time.LocalDate;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class UserResponse {
    UUID id;
    String name;
    String email;
    Long roleId;
    String roleTitle;
    LocalDate dateOfBirth;
    String address;
}
