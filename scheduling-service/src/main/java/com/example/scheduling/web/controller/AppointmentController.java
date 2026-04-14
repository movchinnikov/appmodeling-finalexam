package com.example.scheduling.web.controller;

import com.example.scheduling.domain.entity.Appointment;
import com.example.scheduling.service.AppointmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/scheduling/appointments")
@RequiredArgsConstructor
@Tag(name = "Scheduling API", description = "Appointment management")
public class AppointmentController {

    private final AppointmentService appointmentService;

    @PostMapping
    @Operation(summary = "Create an appointment")
    public ResponseEntity<?> createAppointment(@RequestBody Appointment appointment) {
        return appointmentService.createAppointment(appointment).fold(
                error -> ResponseEntity.badRequest().body(error),
                ResponseEntity::ok
        );
    }

    @GetMapping
    @Operation(summary = "Get all appointments")
    public ResponseEntity<?> getAllAppointments() {
        return appointmentService.getAllAppointments().fold(
                error -> ResponseEntity.badRequest().body(error),
                ResponseEntity::ok
        );
    }
}
