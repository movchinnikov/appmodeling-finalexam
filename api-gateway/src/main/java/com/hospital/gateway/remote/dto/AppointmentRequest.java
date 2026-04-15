package com.hospital.gateway.remote.dto;

import java.time.Instant;
import java.util.UUID;
import lombok.Data;

@Data
public class AppointmentRequest {

    private UUID patientId;
    private UUID doctorId;
    private UUID procedureId;
    private String type;
    private String description;
    private Instant appointmentDate;
}
