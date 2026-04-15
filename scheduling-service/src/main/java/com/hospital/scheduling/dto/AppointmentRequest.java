package com.hospital.scheduling.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.UUID;
import lombok.Data;

@Data
public class AppointmentRequest {

    @NotNull private UUID patientId;

    @NotNull private UUID doctorId;

    private UUID procedureId;

    @NotBlank private String type;

    private String description;

    @NotNull private Instant appointmentDate;
}
