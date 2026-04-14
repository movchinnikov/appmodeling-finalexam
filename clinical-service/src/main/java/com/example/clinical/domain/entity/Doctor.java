package com.example.clinical.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "doctors")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer doctorsId;

    @Column(name = "doctors_name", nullable = false)
    private String doctorsName;

    @Column(name = "doctors_mobile")
    private String doctorsMobile;

    @Column(name = "doctors_email")
    private String doctorsEmail;

    @Column(name = "doctors_address")
    private String doctorsAddress;

    @Column(name = "doctors_password")
    private String doctorsPassword;

    @Column(name = "doctors_username")
    private String doctorsUsername;
}
