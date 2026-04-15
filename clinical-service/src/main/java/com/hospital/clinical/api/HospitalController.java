package com.hospital.clinical.api;

import com.hospital.clinical.domain.Hospital;
import com.hospital.clinical.dto.HospitalRequest;
import com.hospital.clinical.service.HospitalService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/hospitals")
@RequiredArgsConstructor
public class HospitalController {

    private final HospitalService hospitalService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<Hospital> list() {
        return hospitalService.list();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public Hospital get(@PathVariable UUID id) {
        return hospitalService.get(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public Hospital create(@Valid @RequestBody HospitalRequest request) {
        return hospitalService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public Hospital update(@PathVariable UUID id, @Valid @RequestBody HospitalRequest request) {
        return hospitalService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        hospitalService.delete(id);
    }
}
