package com.hospital.clinical.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class HospitalRequest {

    @NotBlank private String name;

    @NotBlank private String type;

    private String description;

    private String place;

    private String address;
}
