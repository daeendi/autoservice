package com.example.autoservice.controller;

import com.example.autoservice.exception.ResourceNotFoundException;
import com.example.autoservice.model.Appointment;
import com.example.autoservice.service.AppointmentService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @GetMapping
    public List<Appointment> getAll() {
        return appointmentService.findAll();
    }

    @GetMapping("/{id}")
    public Appointment getById(@PathVariable Long id) {
        return appointmentService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка с ID " + id + " не найдена"));
    }

    @PostMapping
    public Appointment create(@RequestBody Appointment appointment) {
        return appointmentService.create(
                appointment.getCustomerId(),
                appointment.getCarId(),
                appointment.getServiceItemId(),
                appointment.getMechanicId(),
                appointment.getScheduledAt()
        );
    }

    @GetMapping("/by-customer/{customerId}")
    public List<Appointment> getByCustomer(@PathVariable Long customerId) {
        return appointmentService.findByCustomer(customerId);
    }

    @GetMapping("/by-mechanic/{mechanicId}")
    public List<Appointment> getByMechanic(@PathVariable Long mechanicId) {
        return appointmentService.findByMechanic(mechanicId);
    }

    @PatchMapping("/{id}/cancel")
    public void cancel(@PathVariable Long id) {
        appointmentService.cancel(id);
    }
}