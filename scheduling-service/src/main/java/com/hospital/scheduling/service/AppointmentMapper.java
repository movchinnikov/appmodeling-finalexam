package com.hospital.scheduling.service;

import com.hospital.scheduling.domain.Appointment;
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
                .build();
    }
}
