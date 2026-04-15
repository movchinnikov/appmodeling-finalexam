package com.hospital.clinical.domain;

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
@Table(name = "hospitals")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Hospital {

    @Id
    @Column(name = "hospital_id")
    private UUID id;

    @Column(name = "hospital_name", nullable = false)
    private String name;

    @Column(name = "hospital_type", nullable = false, length = 128)
    private String type;

    @Column(name = "hospital_description", columnDefinition = "TEXT")
    private String description;

    @Column(name = "hospital_place")
    private String place;

    @Column(name = "hospital_address", length = 512)
    private String address;
}
