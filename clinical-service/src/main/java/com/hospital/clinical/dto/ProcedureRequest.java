package com.hospital.clinical.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class ProcedureRequest {

    @NotBlank private String name;

    private String type;

    private String cost;

    private String description;
}
