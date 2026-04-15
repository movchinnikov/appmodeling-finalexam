package com.hospital.clinical.api;

import com.hospital.clinical.dto.DoctorRequest;
import com.hospital.clinical.dto.DoctorResponse;
import com.hospital.clinical.service.DoctorService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/doctors")
@RequiredArgsConstructor
public class DoctorController {

    private final DoctorService doctorService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<DoctorResponse> list() {
        return doctorService.list();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public DoctorResponse get(@PathVariable UUID id) {
        return doctorService.get(id);
    }

    @GetMapping("/me")
    @PreAuthorize("hasRole('DOCTOR')")
    public DoctorResponse me(Authentication authentication) {
        UUID iamUserId = UUID.fromString(authentication.getName());
        return doctorService.findMine(iamUserId);
    }

    @GetMapping("/by-iam/{iamUserId}")
    @PreAuthorize("hasRole('ADMIN') or @doctorAuth.isSelf(authentication, #iamUserId)")
    public DoctorResponse byIam(@PathVariable UUID iamUserId) {
        return doctorService.findByIamUser(iamUserId);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public DoctorResponse create(@Valid @RequestBody DoctorRequest request) {
        return doctorService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public DoctorResponse update(@PathVariable UUID id, @Valid @RequestBody DoctorRequest request) {
        return doctorService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        doctorService.delete(id);
    }
}
