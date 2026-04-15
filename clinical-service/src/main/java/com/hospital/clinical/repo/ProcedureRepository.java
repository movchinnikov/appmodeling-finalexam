package com.hospital.clinical.repo;

import com.hospital.clinical.domain.ProcedureEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProcedureRepository extends JpaRepository<ProcedureEntity, UUID> {}
