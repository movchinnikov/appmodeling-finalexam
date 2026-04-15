package com.hospital.clinical.service;

import com.hospital.clinical.domain.Doctor;
import com.hospital.clinical.domain.Hospital;
import com.hospital.clinical.domain.ProcedureEntity;
import com.hospital.clinical.outbox.OutboxService;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClinicalEvents {

    private final OutboxService outboxService;

    public void hospitalSaved(Hospital h) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventType", "HospitalUpserted");
        payload.put("hospitalId", h.getId().toString());
        payload.put("name", h.getName());
        outboxService.enqueue("Hospital", "HospitalUpserted", payload);
    }

    public void hospitalDeleted(UUID hospitalId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventType", "HospitalDeleted");
        payload.put("hospitalId", hospitalId.toString());
        outboxService.enqueue("Hospital", "HospitalDeleted", payload);
    }

    public void doctorSaved(Doctor d) {
        Map<String, Object> payload = doctorPayload(d);
        payload.put("eventType", "DoctorUpserted");
        outboxService.enqueue("Doctor", "DoctorUpserted", payload);
    }

    public void doctorDeleted(Doctor d) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventType", "DoctorDeleted");
        payload.put("doctorId", d.getId().toString());
        payload.put("hospitalId", d.getHospital().getId().toString());
        outboxService.enqueue("Doctor", "DoctorDeleted", payload);
    }

    public void procedureSaved(ProcedureEntity p) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventType", "ProcedureUpserted");
        payload.put("procedureId", p.getId().toString());
        payload.put("name", p.getName());
        outboxService.enqueue("Procedure", "ProcedureUpserted", payload);
    }

    public void procedureDeleted(UUID procedureId) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("eventType", "ProcedureDeleted");
        payload.put("procedureId", procedureId.toString());
        outboxService.enqueue("Procedure", "ProcedureDeleted", payload);
    }

    private Map<String, Object> doctorPayload(Doctor d) {
        Map<String, Object> payload = new HashMap<>();
        payload.put("doctorId", d.getId().toString());
        payload.put("hospitalId", d.getHospital().getId().toString());
        if (d.getIamUserId() != null) {
            payload.put("iamUserId", d.getIamUserId().toString());
        }
        payload.put("name", d.getName());
        payload.put("specialization", d.getSpecialization());
        return payload;
    }
}
