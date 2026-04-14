package com.example.clinical.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "patients")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer patientId;

    @Column(name = "patient_mobile")
    private String patientMobile;

    @Column(name = "patient_email")
    private String patientEmail;

    @Column(name = "patient_name", nullable = false)
    private String patientName;

    @Column(name = "patient_password")
    private String patientPassword;

    @Column(name = "patient_address")
    private String patientAddress;

    @Column(name = "patient_username")
    private String patientUsername;
}
