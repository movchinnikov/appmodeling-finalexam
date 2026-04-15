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
@Table(name = "procedures")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProcedureEntity {

    @Id
    @Column(name = "procedure_id")
    private UUID id;

    @Column(name = "procedure_name", nullable = false)
    private String name;

    @Column(name = "procedure_type", length = 128)
    private String type;

    @Column(name = "procedure_cost", length = 64)
    private String cost;

    @Column(name = "procedure_description", columnDefinition = "TEXT")
    private String description;
}
