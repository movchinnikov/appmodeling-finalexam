package com.hospital.scheduling.service;

import com.hospital.scheduling.domain.Patient;
import com.hospital.scheduling.dto.PatientResponse;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PatientMapper {

    public PatientResponse toResponse(Patient patient) {
        return PatientResponse.builder()
                .id(patient.getId())
                .iamUserId(patient.getIamUserId())
                .name(patient.getName())
                .mobile(patient.getMobile())
                .email(patient.getEmail())
                .address(patient.getAddress())
                .username(patient.getUsername())
                .build();
    }
}
