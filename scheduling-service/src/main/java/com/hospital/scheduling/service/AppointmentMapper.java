package com.hospital.scheduling.service;

import com.hospital.scheduling.domain.Appointment;
import com.hospital.scheduling.domain.Patient;
import com.hospital.scheduling.dto.AppointmentResponse;
import lombok.experimental.UtilityClass;

@UtilityClass
public class AppointmentMapper {

    public AppointmentResponse toResponse(Appointment appointment) {
        return AppointmentResponse.builder()
                .id(appointment.getId())
                .number(appointment.getNumber())
                .type(appointment.getType())
                .appointmentDate(appointment.getAppointmentDate())
                .description(appointment.getDescription())
                .patientId(appointment.getPatient().getId())
                .doctorId(appointment.getDoctorId())
                .procedureId(appointment.getProcedureId())
                .patientName(patientDisplayName(appointment.getPatient()))
                .doctorName(null)
                .build();
    }

    private static String patientDisplayName(Patient p) {
        if (p.getName() != null && !p.getName().isBlank()) {
            return p.getName();
        }
        if (p.getEmail() != null && !p.getEmail().isBlank()) {
            return p.getEmail();
        }
        if (p.getUsername() != null && !p.getUsername().isBlank()) {
            return p.getUsername();
        }
        if (p.getMobile() != null && !p.getMobile().isBlank()) {
            return p.getMobile();
        }
        return null;
    }
}
