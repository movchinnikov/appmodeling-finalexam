package com.example.scheduling.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Entity
@Table(name = "appointments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Appointment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer appointmentId;

    @Column(name = "appointment_number", nullable = false)
    private String appointmentNumber;

    @Column(name = "appointment_type")
    private String appointmentType;

    @Column(name = "appointment_date")
    private LocalDate appointmentDate;

    @Column(name = "appointment_description")
    private String appointmentDescription;

    @Column(name = "appointment_doctor_id", nullable = false)
    private Integer appointmentDoctorId;
    
    @Column(name = "appointment_patient_id")
    private Integer appointmentPatientId; // Adding patient ID just in case to link correctly though diagram skips it but makes sense in scheduling
}
