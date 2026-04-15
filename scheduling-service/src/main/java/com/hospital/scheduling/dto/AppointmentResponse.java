package com.hospital.scheduling.dto;

import java.time.Instant;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder
public class AppointmentResponse {
    UUID id;
    String number;
    String type;
    Instant appointmentDate;
    String description;
    UUID patientId;
    UUID doctorId;
    UUID procedureId;
}
