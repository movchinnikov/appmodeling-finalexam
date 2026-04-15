package com.hospital.scheduling.api;

import com.hospital.scheduling.dto.PatientCreateRequest;
import com.hospital.scheduling.dto.PatientRequest;
import com.hospital.scheduling.dto.PatientResponse;
import com.hospital.scheduling.service.PatientService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/patients")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService patientService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public List<PatientResponse> list() {
        return patientService.list();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public PatientResponse get(@PathVariable UUID id) {
        return patientService.get(id);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public PatientResponse me(Authentication authentication) {
        UUID iamUserId = UUID.fromString(authentication.getName());
        return patientService.findMine(iamUserId);
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('PATIENT')")
    public PatientResponse updateMe(Authentication authentication, @Valid @RequestBody PatientRequest request) {
        UUID iamUserId = UUID.fromString(authentication.getName());
        return patientService.updateMine(iamUserId, request);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public PatientResponse create(@Valid @RequestBody PatientCreateRequest request) {
        return patientService.createForAdmin(request);
    }
}
