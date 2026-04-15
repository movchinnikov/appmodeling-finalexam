package com.hospital.clinical.service;

import com.hospital.clinical.domain.Doctor;
import com.hospital.clinical.dto.DoctorResponse;
import lombok.experimental.UtilityClass;

@UtilityClass
public class DoctorMapper {

    public DoctorResponse toResponse(Doctor doctor) {
        return DoctorResponse.builder()
                .id(doctor.getId())
                .hospitalId(doctor.getHospital().getId())
                .hospitalName(doctor.getHospital().getName())
                .iamUserId(doctor.getIamUserId())
                .name(doctor.getName())
                .mobile(doctor.getMobile())
                .email(doctor.getEmail())
                .address(doctor.getAddress())
                .username(doctor.getUsername())
                .specialization(doctor.getSpecialization())
                .description(doctor.getDescription())
                .build();
    }
}
