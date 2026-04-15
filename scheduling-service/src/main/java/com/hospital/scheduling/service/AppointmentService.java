package com.hospital.scheduling.service;

import com.hospital.scheduling.api.ResourceNotFoundException;
import com.hospital.scheduling.domain.Appointment;
import com.hospital.scheduling.domain.Patient;
import com.hospital.scheduling.dto.AppointmentRequest;
import com.hospital.scheduling.dto.AppointmentResponse;
import com.hospital.scheduling.integration.ClinicalDoctorClient;
import com.hospital.scheduling.repo.AppointmentRepository;
import com.hospital.scheduling.repo.PatientRepository;
import com.hospital.scheduling.security.SecurityRoles;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final ClinicalDoctorClient clinicalDoctorClient;
    private final SchedulingEvents schedulingEvents;

    public List<AppointmentResponse> list(Authentication authentication, String authorizationHeader) {
        String role = SecurityRoles.primaryRole(authentication);
        UUID iamUserId = UUID.fromString(authentication.getName());
        return switch (role) {
            case "ADMIN" ->
                    withDoctorNames(
                            appointmentRepository.findAllByOrderByAppointmentDateDesc().stream()
                                    .map(AppointmentMapper::toResponse)
                                    .collect(Collectors.toList()),
                            authorizationHeader);
            case "PATIENT" -> {
                Patient patient =
                        patientRepository
                                .findByIamUserId(iamUserId)
                                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
                yield withDoctorNames(
                        appointmentRepository.findByPatient_IdOrderByAppointmentDateDesc(patient.getId()).stream()
                                .map(AppointmentMapper::toResponse)
                                .collect(Collectors.toList()),
                        authorizationHeader);
            }
            case "DOCTOR" -> {
                UUID doctorId = clinicalDoctorClient.resolveDoctorId(iamUserId, authorizationHeader);
                yield withDoctorNames(
                        appointmentRepository.findByDoctorIdOrderByAppointmentDateDesc(doctorId).stream()
                                .map(AppointmentMapper::toResponse)
                                .collect(Collectors.toList()),
                        authorizationHeader);
            }
            default -> throw new AccessDeniedException("Unsupported role for appointments");
        };
    }

    public AppointmentResponse get(UUID id, Authentication authentication, String authorizationHeader) {
        Appointment appointment = appointmentRepository.findById(id).orElseThrow(() -> notFound(id));
        assertCanView(appointment, authentication, authorizationHeader);
        return withDoctorName(AppointmentMapper.toResponse(appointment), authorizationHeader);
    }

    @Transactional
    public AppointmentResponse create(
            AppointmentRequest request, Authentication authentication, String authorizationHeader) {
        String role = SecurityRoles.primaryRole(authentication);
        UUID iamUserId = UUID.fromString(authentication.getName());
        Patient patient =
                patientRepository
                        .findById(request.getPatientId())
                        .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        if ("PATIENT".equals(role)) {
            Patient self =
                    patientRepository
                            .findByIamUserId(iamUserId)
                            .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
            if (!self.getId().equals(patient.getId())) {
                throw new AccessDeniedException("Patients can only book for themselves");
            }
        }
        Appointment appointment =
                Appointment.builder()
                        .id(UUID.randomUUID())
                        .number(newAppointmentNumber())
                        .type(request.getType())
                        .appointmentDate(request.getAppointmentDate())
                        .description(request.getDescription())
                        .patient(patient)
                        .doctorId(request.getDoctorId())
                        .procedureId(request.getProcedureId())
                        .build();
        appointmentRepository.save(appointment);
        schedulingEvents.appointmentSaved(appointment);
        return withDoctorName(AppointmentMapper.toResponse(appointment), authorizationHeader);
    }

    @Transactional
    public AppointmentResponse update(
            UUID id,
            AppointmentRequest request,
            Authentication authentication,
            String authorizationHeader) {
        Appointment existing = appointmentRepository.findById(id).orElseThrow(() -> notFound(id));
        assertCanModify(existing, authentication, authorizationHeader);
        Patient patient =
                patientRepository
                        .findById(request.getPatientId())
                        .orElseThrow(() -> new ResourceNotFoundException("Patient not found"));
        existing.setPatient(patient);
        existing.setDoctorId(request.getDoctorId());
        existing.setProcedureId(request.getProcedureId());
        existing.setType(request.getType());
        existing.setDescription(request.getDescription());
        existing.setAppointmentDate(request.getAppointmentDate());
        schedulingEvents.appointmentSaved(existing);
        return withDoctorName(AppointmentMapper.toResponse(existing), authorizationHeader);
    }

    @Transactional
    public void delete(UUID id, Authentication authentication, String authorizationHeader) {
        Appointment existing = appointmentRepository.findById(id).orElseThrow(() -> notFound(id));
        assertCanModify(existing, authentication, authorizationHeader);
        appointmentRepository.delete(existing);
        schedulingEvents.appointmentDeleted(id);
    }

    private void assertCanView(
            Appointment appointment, Authentication authentication, String authorizationHeader) {
        String role = SecurityRoles.primaryRole(authentication);
        UUID iamUserId = UUID.fromString(authentication.getName());
        if ("ADMIN".equals(role)) {
            return;
        }
        if ("PATIENT".equals(role)) {
            Patient self =
                    patientRepository
                            .findByIamUserId(iamUserId)
                            .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
            if (!appointment.getPatient().getId().equals(self.getId())) {
                throw new AccessDeniedException("Not your appointment");
            }
            return;
        }
        if ("DOCTOR".equals(role)) {
            UUID doctorId = clinicalDoctorClient.resolveDoctorId(iamUserId, authorizationHeader);
            if (!appointment.getDoctorId().equals(doctorId)) {
                throw new AccessDeniedException("Not assigned to this doctor");
            }
            return;
        }
        throw new AccessDeniedException("Unsupported role");
    }

    private void assertCanModify(
            Appointment appointment, Authentication authentication, String authorizationHeader) {
        String role = SecurityRoles.primaryRole(authentication);
        UUID iamUserId = UUID.fromString(authentication.getName());
        if ("ADMIN".equals(role)) {
            return;
        }
        if ("PATIENT".equals(role)) {
            Patient self =
                    patientRepository
                            .findByIamUserId(iamUserId)
                            .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
            if (!appointment.getPatient().getId().equals(self.getId())) {
                throw new AccessDeniedException("Not your appointment");
            }
            return;
        }
        if ("DOCTOR".equals(role)) {
            UUID doctorId = clinicalDoctorClient.resolveDoctorId(iamUserId, authorizationHeader);
            if (!appointment.getDoctorId().equals(doctorId)) {
                throw new AccessDeniedException("Not assigned to this doctor");
            }
            return;
        }
        throw new AccessDeniedException("Unsupported role");
    }

    private String newAppointmentNumber() {
        return "APT-" + UUID.randomUUID();
    }

    private ResourceNotFoundException notFound(UUID id) {
        return new ResourceNotFoundException("Appointment not found: " + id);
    }

    private List<AppointmentResponse> withDoctorNames(
            List<AppointmentResponse> rows, String authorizationHeader) {
        Map<UUID, String> cache = new HashMap<>();
        return rows.stream()
                .map(
                        r -> {
                            UUID did = r.getDoctorId();
                            String name =
                                    cache.computeIfAbsent(
                                            did,
                                            id -> clinicalDoctorClient
                                                    .findDoctorName(id, authorizationHeader)
                                                    .orElse(""));
                            if (name.isEmpty()) {
                                return r;
                            }
                            return r.toBuilder().doctorName(name).build();
                        })
                .collect(Collectors.toList());
    }

    private AppointmentResponse withDoctorName(AppointmentResponse r, String authorizationHeader) {
        return withDoctorNames(List.of(r), authorizationHeader).get(0);
    }
}
