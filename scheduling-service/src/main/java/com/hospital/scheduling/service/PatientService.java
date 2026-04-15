package com.hospital.scheduling.service;

import com.hospital.scheduling.api.BadRequestException;
import com.hospital.scheduling.api.ResourceNotFoundException;
import com.hospital.scheduling.domain.Patient;
import com.hospital.scheduling.dto.PatientCreateRequest;
import com.hospital.scheduling.dto.PatientRequest;
import com.hospital.scheduling.dto.PatientResponse;
import com.hospital.scheduling.repo.PatientRepository;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository patientRepository;

    public List<PatientResponse> list() {
        return patientRepository.findAllByOrderByNameAsc().stream()
                .map(PatientMapper::toResponse)
                .collect(Collectors.toList());
    }

    public PatientResponse get(UUID id) {
        return patientRepository.findById(id).map(PatientMapper::toResponse).orElseThrow(() -> notFound(id));
    }

    public PatientResponse findMine(UUID iamUserId) {
        return patientRepository
                .findByIamUserId(iamUserId)
                .map(PatientMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
    }

    @Transactional
    public PatientResponse updateMine(UUID iamUserId, PatientRequest request) {
        Patient patient =
                patientRepository
                        .findByIamUserId(iamUserId)
                        .orElseThrow(() -> new ResourceNotFoundException("Patient profile not found"));
        patient.setName(request.getName());
        patient.setMobile(request.getMobile());
        patient.setEmail(request.getEmail());
        patient.setAddress(request.getAddress());
        patient.setUsername(request.getUsername());
        return PatientMapper.toResponse(patient);
    }

    @Transactional
    public void ensureFromIam(UUID iamUserId, String email) {
        if (patientRepository.findByIamUserId(iamUserId).isPresent()) {
            return;
        }
        Patient patient =
                Patient.builder()
                        .id(UUID.randomUUID())
                        .iamUserId(iamUserId)
                        .name(displayNameFromEmail(email))
                        .email(email)
                        .username(usernameFromEmail(email))
                        .build();
        patientRepository.save(patient);
    }

    @Transactional
    public void updateEmailFromIam(UUID iamUserId, String email) {
        patientRepository
                .findByIamUserId(iamUserId)
                .ifPresent(
                        p -> {
                            p.setEmail(email);
                            p.setUsername(usernameFromEmail(email));
                        });
    }

    @Transactional
    public void deleteIfExistsByIam(UUID iamUserId) {
        patientRepository.findByIamUserId(iamUserId).ifPresent(patientRepository::delete);
    }

    @Transactional
    public PatientResponse createForAdmin(PatientCreateRequest request) {
        if (patientRepository.findByIamUserId(request.getIamUserId()).isPresent()) {
            throw new BadRequestException("Patient already exists for IAM user");
        }
        Patient patient =
                Patient.builder()
                        .id(UUID.randomUUID())
                        .iamUserId(request.getIamUserId())
                        .name(request.getName())
                        .mobile(request.getMobile())
                        .email(request.getEmail())
                        .address(request.getAddress())
                        .username(request.getUsername())
                        .build();
        patientRepository.save(patient);
        return PatientMapper.toResponse(patient);
    }

    private String usernameFromEmail(String email) {
        if (email == null || !email.contains("@")) {
            return email;
        }
        return email.substring(0, email.indexOf('@'));
    }

    /** Human-readable label when no profile name is set yet (appointments UI, lists). */
    private String displayNameFromEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        int at = email.indexOf('@');
        if (at <= 0) {
            return email.trim();
        }
        return email.substring(0, at).trim();
    }

    private ResourceNotFoundException notFound(UUID id) {
        return new ResourceNotFoundException("Patient not found: " + id);
    }
}
