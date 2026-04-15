package com.hospital.clinical.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Data;

@Data
public class DoctorRequest {

    @NotNull private UUID hospitalId;

    /** Set when linking an IAM account to this doctor profile. */
    private UUID iamUserId;

    @NotBlank private String name;

    private String mobile;

    private String email;

    private String address;

    private String username;

    @NotBlank private String specialization;

    private String description;
}
