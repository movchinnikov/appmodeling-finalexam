package com.hospital.clinical.repo;

import com.hospital.clinical.domain.Hospital;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface HospitalRepository extends JpaRepository<Hospital, UUID> {}
