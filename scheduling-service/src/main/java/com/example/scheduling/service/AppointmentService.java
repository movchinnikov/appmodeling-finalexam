package com.example.scheduling.service;

import com.example.scheduling.domain.entity.Appointment;
import com.example.scheduling.domain.uow.SchedulingUnitOfWork;
import io.vavr.control.Either;
import io.vavr.control.Try;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AppointmentService {

    private final SchedulingUnitOfWork uow;

    public Either<String, Appointment> createAppointment(Appointment appointment) {
        log.info("Creating new appointment: {}", appointment.getAppointmentNumber());
        return Try.of(() -> uow.appointments().save(appointment))
                .toEither()
                .mapLeft(Throwable::getMessage);
    }

    public Either<String, List<Appointment>> getAllAppointments() {
        log.info("Fetching all appointments");
        return Try.of(() -> uow.appointments().findAll())
                .toEither()
                .mapLeft(Throwable::getMessage);
    }
}
