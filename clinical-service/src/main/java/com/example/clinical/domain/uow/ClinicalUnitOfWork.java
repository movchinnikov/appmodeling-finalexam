package com.example.clinical.domain.uow;

import com.example.clinical.domain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
@Transactional
public class ClinicalUnitOfWork {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final HospitalRepository hospitalRepository;
    private final MedicineRepository medicineRepository;
    private final OutboxMessageRepository outboxMessageRepository;

    public PatientRepository patients() { return patientRepository; }
    public DoctorRepository doctors() { return doctorRepository; }
    public HospitalRepository hospitals() { return hospitalRepository; }
    public MedicineRepository medicines() { return medicineRepository; }
    public OutboxMessageRepository outbox() { return outboxMessageRepository; }
}
