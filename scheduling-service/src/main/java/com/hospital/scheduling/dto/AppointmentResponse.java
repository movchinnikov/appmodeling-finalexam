package com.hospital.scheduling.dto;

import java.time.Instant;
import java.util.UUID;
import lombok.Builder;
import lombok.Value;

@Value
@Builder(toBuilder = true)
public class AppointmentResponse {
    UUID id;
    String number;
    String type;
    Instant appointmentDate;
    String description;
    UUID patientId;
    UUID doctorId;
    UUID procedureId;
    /** From scheduling.patients (name or email); for UI. */
    String patientName;
    /** Resolved from clinical-service for UI; may be null if clinical is unreachable. */
    String doctorName;
}
