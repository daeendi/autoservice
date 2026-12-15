package com.example.autoservice.repository;

import com.example.autoservice.model.Appointment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    List<Appointment> findByCustomerId(Long customerId);
    List<Appointment> findByStatus(Appointment.Status status);
    List<Appointment> findByMechanicId(Long mechanicId);
}