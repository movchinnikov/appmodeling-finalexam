package com.hospital.scheduling.repo;

import com.hospital.scheduling.domain.Patient;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PatientRepository extends JpaRepository<Patient, UUID> {

    Optional<Patient> findByIamUserId(UUID iamUserId);

    List<Patient> findAllByOrderByNameAsc();
}
