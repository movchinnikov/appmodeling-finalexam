package com.example.clinical.web.controller;

import com.example.clinical.domain.entity.Doctor;
import com.example.clinical.domain.entity.Patient;
import com.example.clinical.service.DoctorService;
import com.example.clinical.service.PatientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/clinical")
@RequiredArgsConstructor
@Tag(name = "Clinical API", description = "Clinical entity management")
public class ClinicalController {

    private final PatientService patientService;
    private final DoctorService doctorService;

    @PostMapping("/patients")
    @Operation(summary = "Create a new patient")
    public ResponseEntity<?> createPatient(@RequestBody Patient patient) {
        return patientService.createPatient(patient).fold(
                error -> ResponseEntity.badRequest().body(error),
                ResponseEntity::ok
        );
    }

    @GetMapping("/patients")
    @Operation(summary = "Get all patients")
    public ResponseEntity<?> getAllPatients() {
        return patientService.getAllPatients().fold(
                error -> ResponseEntity.badRequest().body(error),
                ResponseEntity::ok
        );
    }

    @PostMapping("/doctors")
    @Operation(summary = "Create a new doctor")
    public ResponseEntity<?> createDoctor(@RequestBody Doctor doctor) {
        return doctorService.createDoctor(doctor).fold(
                error -> ResponseEntity.badRequest().body(error),
                ResponseEntity::ok
        );
    }
}
