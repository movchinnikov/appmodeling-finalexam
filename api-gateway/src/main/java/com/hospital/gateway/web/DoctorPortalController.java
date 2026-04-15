package com.hospital.gateway.web;

import com.hospital.gateway.remote.SchedulingRemoteClient;
import com.hospital.gateway.remote.dto.AppointmentRequest;
import com.hospital.gateway.remote.dto.AppointmentResponse;
import com.hospital.gateway.remote.dto.PatientResponse;
import com.hospital.gateway.security.CurrentUser;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/doctor")
@RequiredArgsConstructor
public class DoctorPortalController {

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
        List<PatientResponse> patients = schedulingRemoteClient.listPatients(token);
        var doctors = schedulingRemoteClient.listDoctorsForBooking(token);
        var procedures = schedulingRemoteClient.listProceduresForBooking(token);
        AppointmentViewHelper.enrichForDoctorPortal(appointments, patients, doctors);
        fillMissingPatientLabels(appointments, token);
        model.addAttribute("appointments", appointments);
        model.addAttribute("patients", patients != null ? patients : List.of());
        model.addAttribute("doctors", doctors != null ? doctors : List.of());
        model.addAttribute("procedures", procedures != null ? procedures : List.of());
        return "doctor/home";
    }

    @PostMapping("/appointments")
    public String createForPatient(
            @RequestParam UUID patientId,
            @RequestParam UUID doctorId,
            @RequestParam(required = false) String procedureId,
            @RequestParam String type,
            @RequestParam(required = false) String description,
            @RequestParam String appointmentDate) {
        String token = CurrentUser.requireToken();
        AppointmentRequest req = new AppointmentRequest();
        req.setPatientId(patientId);
        req.setDoctorId(doctorId);
        if (procedureId != null && !procedureId.isBlank()) {
            req.setProcedureId(UUID.fromString(procedureId));
        }
        req.setType(type);
        req.setDescription(description);
        req.setAppointmentDate(Instant.parse(appointmentDate));
        schedulingRemoteClient.createAppointment(req, token);
        return "redirect:/doctor";
    }

    /** When patientName is still empty, load each patient once from scheduling (GET /patients/{id}). */
    private void fillMissingPatientLabels(List<AppointmentResponse> appointments, String token) {
        if (appointments == null || appointments.isEmpty()) {
            return;
        }
        Map<UUID, String> cache = new HashMap<>();
        for (AppointmentResponse a : appointments) {
            if (a.getPatientId() == null) {
                continue;
            }
            if (a.getPatientName() != null && !a.getPatientName().isBlank()) {
                continue;
            }
            UUID pid = a.getPatientId();
            if (!cache.containsKey(pid)) {
                String label = "";
                PatientResponse p = schedulingRemoteClient.getPatient(pid, token);
                if (p != null) {
                    label = firstNonBlank(p.getName(), p.getEmail(), p.getUsername(), p.getMobile());
                    if (label == null) {
                        label = "";
                    }
                }
                cache.put(pid, label);
            }
            String resolved = cache.get(pid);
            if (resolved != null && !resolved.isBlank()) {
                a.setPatientName(resolved);
            }
        }
    }

    private static String firstNonBlank(String... parts) {
        for (String s : parts) {
            if (s != null && !s.isBlank()) {
                return s;
            }
        }
        return null;
    }
}
