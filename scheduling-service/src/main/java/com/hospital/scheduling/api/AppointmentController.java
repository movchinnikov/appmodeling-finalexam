package com.hospital.scheduling.api;

import com.hospital.scheduling.dto.AppointmentRequest;
import com.hospital.scheduling.dto.AppointmentResponse;
import com.hospital.scheduling.service.AppointmentService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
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
@RequestMapping("/api/v1/appointments")
@RequiredArgsConstructor
public class AppointmentController {

    private final AppointmentService appointmentService;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','PATIENT')")
    public List<AppointmentResponse> list(Authentication authentication, HttpServletRequest request) {
        return appointmentService.list(authentication, request.getHeader(HttpHeaders.AUTHORIZATION));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','PATIENT')")
    public AppointmentResponse get(
            @PathVariable UUID id, Authentication authentication, HttpServletRequest request) {
        return appointmentService.get(id, authentication, request.getHeader(HttpHeaders.AUTHORIZATION));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','PATIENT')")
    public AppointmentResponse create(
            @Valid @RequestBody AppointmentRequest body,
            Authentication authentication,
            HttpServletRequest request) {
        return appointmentService.create(body, authentication, request.getHeader(HttpHeaders.AUTHORIZATION));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','PATIENT')")
    public AppointmentResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody AppointmentRequest body,
            Authentication authentication,
            HttpServletRequest request) {
        return appointmentService.update(id, body, authentication, request.getHeader(HttpHeaders.AUTHORIZATION));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','PATIENT')")
    public void delete(@PathVariable UUID id, Authentication authentication, HttpServletRequest request) {
        appointmentService.delete(id, authentication, request.getHeader(HttpHeaders.AUTHORIZATION));
    }
}
