package com.hospital.iam.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class PermissionRequest {

    @NotNull private Long roleId;

    @NotBlank private String title;

    @NotBlank private String module;

    private String description;
}
