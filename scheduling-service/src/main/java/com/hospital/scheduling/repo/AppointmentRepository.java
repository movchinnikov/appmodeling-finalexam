package com.hospital.scheduling.repo;

import com.hospital.scheduling.domain.Appointment;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppointmentRepository extends JpaRepository<Appointment, UUID> {

    List<Appointment> findAllByOrderByAppointmentDateDesc();

    List<Appointment> findByPatient_IdOrderByAppointmentDateDesc(UUID patientId);

    List<Appointment> findByDoctorIdOrderByAppointmentDateDesc(UUID doctorId);
}
