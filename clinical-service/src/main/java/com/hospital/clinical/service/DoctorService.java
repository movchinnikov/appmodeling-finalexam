package com.hospital.clinical.service;

import com.hospital.clinical.api.BadRequestException;
import com.hospital.clinical.api.ResourceNotFoundException;
import com.hospital.clinical.domain.Doctor;
import com.hospital.clinical.domain.Hospital;
import com.hospital.clinical.dto.DoctorRequest;
import com.hospital.clinical.dto.DoctorResponse;
import com.hospital.clinical.repo.DoctorRepository;
import com.hospital.clinical.repo.HospitalRepository;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository doctorRepository;
    private final HospitalRepository hospitalRepository;
    private final ClinicalEvents clinicalEvents;

    public List<DoctorResponse> list() {
        return doctorRepository.findAll().stream()
                .map(DoctorMapper::toResponse)
                .collect(Collectors.toList());
    }

    public DoctorResponse get(UUID id) {
        return doctorRepository.findById(id).map(DoctorMapper::toResponse).orElseThrow(() -> notFound(id));
    }

    public DoctorResponse findMine(UUID iamUserId) {
        return doctorRepository
                .findByIamUserId(iamUserId)
                .map(DoctorMapper::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor profile not linked for this user"));
    }

    public DoctorResponse findByIamUser(UUID iamUserId) {
        return findMine(iamUserId);
    }

    @Transactional
    public DoctorResponse create(DoctorRequest request) {
        Hospital hospital =
                hospitalRepository
                        .findById(request.getHospitalId())
                        .orElseThrow(() -> new BadRequestException("Hospital not found"));
        if (request.getIamUserId() != null
                && doctorRepository.findByIamUserId(request.getIamUserId()).isPresent()) {
            throw new BadRequestException("Doctor already linked to this IAM user");
        }
        Doctor doctor =
                Doctor.builder()
                        .id(UUID.randomUUID())
                        .hospital(hospital)
                        .iamUserId(request.getIamUserId())
                        .name(request.getName())
                        .mobile(request.getMobile())
                        .email(request.getEmail())
                        .address(request.getAddress())
                        .username(request.getUsername())
                        .specialization(request.getSpecialization())
                        .description(request.getDescription())
                        .build();
        doctorRepository.save(doctor);
        clinicalEvents.doctorSaved(doctor);
        return DoctorMapper.toResponse(doctor);
    }

    @Transactional
    public DoctorResponse update(UUID id, DoctorRequest request) {
        Doctor doctor = doctorRepository.findById(id).orElseThrow(() -> notFound(id));
        Hospital hospital =
                hospitalRepository
                        .findById(request.getHospitalId())
                        .orElseThrow(() -> new BadRequestException("Hospital not found"));
        if (request.getIamUserId() != null) {
            doctorRepository
                    .findByIamUserId(request.getIamUserId())
                    .filter(other -> !other.getId().equals(id))
                    .ifPresent(
                            other -> {
                                throw new BadRequestException("Doctor already linked to this IAM user");
                            });
        }
        doctor.setHospital(hospital);
        doctor.setIamUserId(request.getIamUserId());
        doctor.setName(request.getName());
        doctor.setMobile(request.getMobile());
        doctor.setEmail(request.getEmail());
        doctor.setAddress(request.getAddress());
        doctor.setUsername(request.getUsername());
        doctor.setSpecialization(request.getSpecialization());
        doctor.setDescription(request.getDescription());
        clinicalEvents.doctorSaved(doctor);
        return DoctorMapper.toResponse(doctor);
    }

    @Transactional
    public void delete(UUID id) {
        Doctor doctor = doctorRepository.findById(id).orElseThrow(() -> notFound(id));
        doctorRepository.delete(doctor);
        clinicalEvents.doctorDeleted(doctor);
    }

    private ResourceNotFoundException notFound(UUID id) {
        return new ResourceNotFoundException("Doctor not found: " + id);
    }
}
