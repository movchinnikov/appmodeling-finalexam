package com.example.clinical.domain.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "medicines")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Medicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer medicinesId;

    @Column(name = "medicines_name", nullable = false)
    private String medicinesName;

    @Column(name = "medicines_company")
    private String medicinesCompany;

    @Column(name = "medicines_cost")
    private String medicinesCost;

    @Column(name = "medicines_type")
    private String medicinesType;

    @Column(name = "medicines_description")
    private String medicinesDescription;
}
