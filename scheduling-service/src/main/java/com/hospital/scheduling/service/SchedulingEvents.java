package com.hospital.scheduling.service;

import com.hospital.scheduling.domain.Appointment;
import com.hospital.scheduling.outbox.OutboxService;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SchedulingEvents {

    private final OutboxService outboxService;

    public void appointmentSaved(Appointment appointment) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventType", "AppointmentUpserted");
        payload.put("appointmentId", appointment.getId().toString());
        payload.put("appointmentNumber", appointment.getNumber());
        payload.put("patientId", appointment.getPatient().getId().toString());
        payload.put("doctorId", appointment.getDoctorId().toString());
        if (appointment.getProcedureId() != null) {
            payload.put("procedureId", appointment.getProcedureId().toString());
        }
        payload.put("appointmentDate", appointment.getAppointmentDate().toString());
        outboxService.enqueue("Appointment", "AppointmentUpserted", payload);
    }

    public void appointmentDeleted(UUID appointmentId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventType", "AppointmentDeleted");
        payload.put("appointmentId", appointmentId.toString());
        outboxService.enqueue("Appointment", "AppointmentDeleted", payload);
    }
}
