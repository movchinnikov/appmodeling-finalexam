package com.hospital.clinical.service;

import com.hospital.clinical.api.BadRequestException;
import com.hospital.clinical.api.ResourceNotFoundException;
import com.hospital.clinical.domain.Hospital;
import com.hospital.clinical.dto.HospitalRequest;
import com.hospital.clinical.repo.DoctorRepository;
import com.hospital.clinical.repo.HospitalRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class HospitalService {

    private final HospitalRepository hospitalRepository;
    private final DoctorRepository doctorRepository;
    private final ClinicalEvents clinicalEvents;

    public List<Hospital> list() {
        return hospitalRepository.findAll();
    }

    public Hospital get(UUID id) {
        return hospitalRepository.findById(id).orElseThrow(() -> notFound(id));
    }

    @Transactional
    public Hospital create(HospitalRequest request) {
        Hospital hospital =
                Hospital.builder()
                        .id(UUID.randomUUID())
                        .name(request.getName())
                        .type(request.getType())
                        .description(request.getDescription())
                        .place(request.getPlace())
                        .address(request.getAddress())
                        .build();
        hospitalRepository.save(hospital);
        clinicalEvents.hospitalSaved(hospital);
        return hospital;
    }

    @Transactional
    public Hospital update(UUID id, HospitalRequest request) {
        Hospital hospital = get(id);
        hospital.setName(request.getName());
        hospital.setType(request.getType());
        hospital.setDescription(request.getDescription());
        hospital.setPlace(request.getPlace());
        hospital.setAddress(request.getAddress());
        clinicalEvents.hospitalSaved(hospital);
        return hospital;
    }

    @Transactional
    public void delete(UUID id) {
        Hospital hospital = get(id);
        if (!doctorRepository.findByHospital_Id(id).isEmpty()) {
            throw new BadRequestException("Hospital still has doctors assigned");
        }
        hospitalRepository.delete(hospital);
        clinicalEvents.hospitalDeleted(id);
    }

    private ResourceNotFoundException notFound(UUID id) {
        return new ResourceNotFoundException("Hospital not found: " + id);
    }
}
