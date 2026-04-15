package com.hospital.clinical.api;

import com.hospital.clinical.domain.ProcedureEntity;
import com.hospital.clinical.dto.ProcedureRequest;
import com.hospital.clinical.service.ProcedureService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/procedures")
@RequiredArgsConstructor
public class ProcedureController {

    private final ProcedureService procedureService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    public List<ProcedureEntity> list() {
        return procedureService.list();
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    public ProcedureEntity get(@PathVariable UUID id) {
        return procedureService.get(id);
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ProcedureEntity create(@Valid @RequestBody ProcedureRequest request) {
        return procedureService.create(request);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ProcedureEntity update(@PathVariable UUID id, @Valid @RequestBody ProcedureRequest request) {
        return procedureService.update(id, request);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(@PathVariable UUID id) {
        procedureService.delete(id);
    }
}
