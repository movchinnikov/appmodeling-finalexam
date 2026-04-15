package com.hospital.scheduling.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class PatientRequest {

    @Size(max = 255) private String name;

    @Size(max = 64) private String mobile;

    @Email private String email;

    @Size(max = 512) private String address;

    @Size(max = 128) private String username;
}
