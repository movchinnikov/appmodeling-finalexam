package com.example.clinical.service;

import com.example.clinical.domain.entity.Doctor;
import com.example.clinical.domain.entity.OutboxMessage;
import com.example.clinical.domain.uow.ClinicalUnitOfWork;
import io.vavr.control.Either;
import io.vavr.control.Try;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class DoctorService {

    private final ClinicalUnitOfWork uow;

    @Transactional
    public Either<String, Doctor> createDoctor(Doctor doctor) {
        log.info("Creating new doctor: {}", doctor.getDoctorsName());
        return Try.of(() -> {
            Doctor saved = uow.doctors().save(doctor);

            OutboxMessage outboxMessage = OutboxMessage.builder()
                    .aggregateType("Doctor")
                    .aggregateId(String.valueOf(saved.getDoctorsId()))
                    .type("DoctorCreated")
                    .payload("{\"doctorsId\": " + saved.getDoctorsId() + ", \"doctorsName\": \"" + saved.getDoctorsName() + "\"}")
                    .createdAt(LocalDateTime.now())
                    .build();
            uow.outbox().save(outboxMessage);

            return saved;
        }).toEither().mapLeft(Throwable::getMessage);
    }
}
