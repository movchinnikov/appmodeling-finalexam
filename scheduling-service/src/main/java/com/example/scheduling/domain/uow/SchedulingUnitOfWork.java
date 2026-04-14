package com.example.scheduling.domain.uow;

import com.example.scheduling.domain.repository.AppointmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SchedulingUnitOfWork {
    private final AppointmentRepository appointmentRepository;

    public AppointmentRepository appointments() {
        return appointmentRepository;
    }
}
