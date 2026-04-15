package com.hospital.gateway.web;

import com.hospital.gateway.remote.SchedulingRemoteClient;
import com.hospital.gateway.remote.dto.AppointmentRequest;
import com.hospital.gateway.remote.dto.AppointmentResponse;
import com.hospital.gateway.remote.dto.DoctorResponse;
import com.hospital.gateway.remote.dto.PatientResponse;
import com.hospital.gateway.remote.dto.ProcedureResponse;
import com.hospital.gateway.security.CurrentUser;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientPortalController {

    private final SchedulingRemoteClient schedulingRemoteClient;

    @GetMapping
    public String home(Model model) {
        String token = CurrentUser.requireToken();
        List<AppointmentResponse> appointments = schedulingRemoteClient.listAppointments(token);
        if (appointments == null) {
            appointments = new ArrayList<>();
        } else {
            appointments = new ArrayList<>(appointments);
        }
        PatientResponse me = null;
        try {
            me = schedulingRemoteClient.patientMe(token);
            model.addAttribute("patient", me);
        } catch (Exception ex) {
            model.addAttribute(
                    "patient",
                    null);
            model.addAttribute(
                    "error",
                    "Patient profile is still provisioning from IAM/Kafka. Wait a few seconds and refresh.");
        }
        List<DoctorResponse> doctors = schedulingRemoteClient.listDoctorsForBooking(token);
        List<ProcedureResponse> procedures = schedulingRemoteClient.listProceduresForBooking(token);
        AppointmentViewHelper.enrichForPatientPortal(appointments, doctors, me);
        model.addAttribute("appointments", appointments);
        model.addAttribute("doctors", doctors != null ? doctors : List.of());
        model.addAttribute("procedures", procedures != null ? procedures : List.of());
        return "patient/home";
    }

    @PostMapping("/appointments")
    public String createAppointment(
            @RequestParam String doctorId,
            @RequestParam(required = false) String procedureId,
            @RequestParam String type,
            @RequestParam(required = false) String description,
            @RequestParam String appointmentDate,
            Model model) {
        String token = CurrentUser.requireToken();
        try {
            PatientResponse me = schedulingRemoteClient.patientMe(token);
            AppointmentRequest req = new AppointmentRequest();
            req.setPatientId(me.getId());
            req.setDoctorId(java.util.UUID.fromString(doctorId));
            if (procedureId != null && !procedureId.isBlank()) {
                req.setProcedureId(java.util.UUID.fromString(procedureId));
            }
            req.setType(type);
            req.setDescription(description);
            req.setAppointmentDate(Instant.parse(appointmentDate));
            schedulingRemoteClient.createAppointment(req, token);
            return "redirect:/patient";
        } catch (DateTimeParseException ex) {
            model.addAttribute("error", "Invalid date/time (use ISO-8601 UTC, e.g. 2026-06-01T15:00:00Z)");
            return home(model);
        } catch (Exception ex) {
            model.addAttribute("error", ex.getMessage());
            return home(model);
        }
    }
}
