package com.hospital.scheduling.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "patients")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Patient {

    @Id
    @Column(name = "patient_id")
    private UUID id;

    @Column(name = "iam_user_id", nullable = false, unique = true)
    private UUID iamUserId;

    @Column(name = "patient_name")
    private String name;

    @Column(name = "patient_mobile", length = 64)
    private String mobile;

    @Column(name = "patient_email")
    private String email;

    @Column(name = "patient_address", length = 512)
    private String address;

    @Column(name = "patient_username", length = 128)
    private String username;
}
