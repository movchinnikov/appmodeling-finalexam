package com.hospital.scheduling.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
public class PatientCreateRequest extends PatientRequest {

    @NotNull private UUID iamUserId;
}
