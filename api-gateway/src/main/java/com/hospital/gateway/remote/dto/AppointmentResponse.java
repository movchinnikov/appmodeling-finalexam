package com.hospital.gateway.remote.dto;

import java.time.Instant;
import java.util.UUID;
import lombok.Data;

@Data
public class AppointmentResponse {

    private UUID id;
    private String number;
    private String type;
    private Instant appointmentDate;
    private String description;
    private UUID patientId;
    private UUID doctorId;
    private UUID procedureId;
    private String patientName;
    private String doctorName;
}
