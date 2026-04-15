package com.hospital.clinical.api;

import com.hospital.clinical.domain.Hospital;
import com.hospital.clinical.domain.ProcedureEntity;
import com.hospital.clinical.dto.DoctorResponse;
import com.hospital.clinical.service.DoctorService;
import com.hospital.clinical.service.HospitalService;
import com.hospital.clinical.service.ProcedureService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/public")
@RequiredArgsConstructor
public class PublicCatalogController {

    private final DoctorService doctorService;
    private final HospitalService hospitalService;
    private final ProcedureService procedureService;

    @GetMapping("/doctors")
    public List<DoctorResponse> publicDoctors() {
        return doctorService.list();
    }

    @GetMapping("/hospitals")
    public List<Hospital> publicHospitals() {
        return hospitalService.list();
    }

    @GetMapping("/procedures")
    public List<ProcedureEntity> publicProcedures() {
        return procedureService.list();
    }
}
