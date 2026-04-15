package com.hospital.gateway.graphql;

import com.hospital.gateway.remote.ClinicalRemoteClient;
import com.hospital.gateway.remote.SchedulingRemoteClient;
import com.hospital.gateway.remote.dto.AppointmentResponse;
import com.hospital.gateway.remote.dto.DoctorResponse;
import com.hospital.gateway.remote.dto.ProcedureResponse;
import com.hospital.gateway.security.CurrentUser;
import java.util.List;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.graphql.data.method.annotation.QueryMapping;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class CatalogGraphqlController {

    private final ClinicalRemoteClient clinicalRemoteClient;
    private final SchedulingRemoteClient schedulingRemoteClient;

    @QueryMapping
    public List<Doctor> publicDoctors() {
        return clinicalRemoteClient.publicDoctors().stream().map(this::toDoctor).collect(Collectors.toList());
    }

    @QueryMapping
    public List<Procedure> publicProcedures() {
        return clinicalRemoteClient.publicProcedures().stream()
                .map(this::toProcedure)
                .collect(Collectors.toList());
    }

    @QueryMapping
    @PreAuthorize("isAuthenticated()")
    public List<Appointment> myAppointments() {
        String token = CurrentUser.requireToken();
        List<AppointmentResponse> list = schedulingRemoteClient.listAppointments(token);
        if (list == null) {
            return List.of();
        }
        return list.stream().map(this::toAppointment).collect(Collectors.toList());
    }

    private Doctor toDoctor(DoctorResponse r) {
        return new Doctor(
                r.getId().toString(),
                r.getName(),
                r.getSpecialization(),
                r.getDescription(),
                r.getHospitalName());
    }

    private Procedure toProcedure(ProcedureResponse r) {
        return new Procedure(
                r.getId().toString(), r.getName(), r.getType(), r.getCost(), r.getDescription());
    }

    private Appointment toAppointment(AppointmentResponse r) {
        return new Appointment(
                r.getId().toString(),
                r.getNumber(),
                r.getType(),
                r.getAppointmentDate().toString(),
                r.getDescription(),
                r.getPatientId().toString(),
                r.getPatientName(),
                r.getDoctorId().toString(),
                r.getDoctorName(),
                r.getProcedureId() != null ? r.getProcedureId().toString() : null);
    }

    public record Doctor(
            String id,
            String name,
            String specialization,
            String description,
            String hospitalName) {}

    public record Procedure(
            String id, String name, String type, String cost, String description) {}

    public record Appointment(
            String id,
            String number,
            String type,
            String appointmentDate,
            String description,
            String patientId,
            String patientName,
            String doctorId,
            String doctorName,
            String procedureId) {}
}
