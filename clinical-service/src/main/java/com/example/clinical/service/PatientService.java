package com.example.clinical.service;

import com.example.clinical.domain.entity.OutboxMessage;
import com.example.clinical.domain.entity.Patient;
import com.example.clinical.domain.uow.ClinicalUnitOfWork;
import io.vavr.control.Either;
import io.vavr.control.Try;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientService {

    private final ClinicalUnitOfWork uow;

    @Transactional
    public Either<String, Patient> createPatient(Patient patient) {
        log.info("Creating new patient: {}", patient.getPatientName());
        return Try.of(() -> {
            Patient saved = uow.patients().save(patient);
            
            OutboxMessage outboxMessage = OutboxMessage.builder()
                    .aggregateType("Patient")
                    .aggregateId(String.valueOf(saved.getPatientId()))
                    .type("PatientCreated")
                    .payload("{\"patientId\": " + saved.getPatientId() + ", \"patientName\": \"" + saved.getPatientName() + "\"}")
                    .createdAt(LocalDateTime.now())
                    .build();
            uow.outbox().save(outboxMessage);

            return saved;
        }).toEither().mapLeft(Throwable::getMessage);
    }

    public Either<String, List<Patient>> getAllPatients() {
        log.info("Fetching all patients");
        return Try.of(() -> uow.patients().findAll())
                .toEither()
                .mapLeft(Throwable::getMessage);
    }
}
