package com.hospital.clinical.service;

import com.hospital.clinical.api.ResourceNotFoundException;
import com.hospital.clinical.domain.ProcedureEntity;
import com.hospital.clinical.dto.ProcedureRequest;
import com.hospital.clinical.repo.ProcedureRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProcedureService {

    private final ProcedureRepository procedureRepository;
    private final ClinicalEvents clinicalEvents;

    public List<ProcedureEntity> list() {
        return procedureRepository.findAll();
    }

    public ProcedureEntity get(UUID id) {
        return procedureRepository.findById(id).orElseThrow(() -> notFound(id));
    }

    @Transactional
    public ProcedureEntity create(ProcedureRequest request) {
        ProcedureEntity entity =
                ProcedureEntity.builder()
                        .id(UUID.randomUUID())
                        .name(request.getName())
                        .type(request.getType())
                        .cost(request.getCost())
                        .description(request.getDescription())
                        .build();
        procedureRepository.save(entity);
        clinicalEvents.procedureSaved(entity);
        return entity;
    }

    @Transactional
    public ProcedureEntity update(UUID id, ProcedureRequest request) {
        ProcedureEntity entity = get(id);
        entity.setName(request.getName());
        entity.setType(request.getType());
        entity.setCost(request.getCost());
        entity.setDescription(request.getDescription());
        clinicalEvents.procedureSaved(entity);
        return entity;
    }

    @Transactional
    public void delete(UUID id) {
        ProcedureEntity entity = get(id);
        procedureRepository.delete(entity);
        clinicalEvents.procedureDeleted(id);
    }

    private ResourceNotFoundException notFound(UUID id) {
        return new ResourceNotFoundException("Procedure not found: " + id);
    }
}
