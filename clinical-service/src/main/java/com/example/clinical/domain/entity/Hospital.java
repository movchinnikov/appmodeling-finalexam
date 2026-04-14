package com.example.clinical.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "hospitals")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hospital {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer hospitalId;

    @Column(name = "hospital_name", nullable = false)
    private String hospitalName;

    @Column(name = "hospital_type")
    private String hospitalType;

    @Column(name = "hospital_description")
    private String hospitalDescription;

    @Column(name = "hospital_place")
    private String hospitalPlace;

    @Column(name = "hospital_address")
    private String hospitalAddress;

    @Column(name = "hospital_doctor_id")
    private Integer hospitalDoctorId;
}
