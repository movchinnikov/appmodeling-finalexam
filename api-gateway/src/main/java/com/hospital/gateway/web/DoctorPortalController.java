package com.hospital.gateway.web;

import com.hospital.gateway.remote.SchedulingRemoteClient;
import com.hospital.gateway.remote.dto.AppointmentRequest;
import com.hospital.gateway.remote.dto.AppointmentResponse;
import com.hospital.gateway.remote.dto.PatientResponse;
import com.hospital.gateway.security.CurrentUser;
import java.time.Instant;
import java.util.List;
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
        List<PatientResponse> patients = schedulingRemoteClient.listPatients(token);
        var doctors = schedulingRemoteClient.listDoctorsForBooking(token);
        var procedures = schedulingRemoteClient.listProceduresForBooking(token);
        model.addAttribute("appointments", appointments != null ? appointments : List.of());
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
}
