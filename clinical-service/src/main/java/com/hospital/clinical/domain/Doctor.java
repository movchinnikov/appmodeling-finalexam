package com.hospital.clinical.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "doctors")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Doctor {

    @Id
    @Column(name = "doctor_id")
    private UUID id;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "hospital_id", nullable = false)
    private Hospital hospital;

    @Column(name = "iam_user_id", unique = true)
    private UUID iamUserId;

    @Column(name = "doctors_name", nullable = false)
    private String name;

    @Column(name = "doctors_mobile", length = 64)
    private String mobile;

    @Column(name = "doctors_email")
    private String email;

    @Column(name = "doctors_address", length = 512)
    private String address;

    @Column(name = "doctors_username", length = 128)
    private String username;

    @Column(name = "specialization", nullable = false)
    private String specialization;

    @Column(name = "description", columnDefinition = "TEXT")
    private String description;
}
