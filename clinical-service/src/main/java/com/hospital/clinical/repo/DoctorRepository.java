package com.hospital.clinical.repo;

import com.hospital.clinical.domain.Doctor;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor, UUID> {

    Optional<Doctor> findByIamUserId(UUID iamUserId);

    List<Doctor> findByHospital_Id(UUID hospitalId);
}
