package com.example.autoservice.controller;

import com.example.autoservice.exception.ResourceNotFoundException;
import com.example.autoservice.model.Appointment;
import com.example.autoservice.model.User;
import com.example.autoservice.service.AppointmentService;
import com.example.autoservice.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {

    private final AppointmentService appointmentService;
    private final UserService userService;

    public AppointmentController(AppointmentService appointmentService, UserService userService) {
        this.appointmentService = appointmentService;
        this.userService = userService;
    }

    @GetMapping
    public List<Appointment> getAll(Authentication authentication) {
        String currentEmail = authentication.getName();
        User currentUser = userService.findByEmail(currentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Текущий пользователь не найден"));

        if (currentUser.getRole().name().equals("CUSTOMER")) {
            return appointmentService.findByCustomer(currentUser.getId());
        }
        return appointmentService.findAll();
    }

    @GetMapping("/{id}")
    public Appointment getById(@PathVariable Long id) {
        return appointmentService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Заявка с ID " + id + " не найдена"));
    }

    @PostMapping
    public Appointment create(@RequestBody Appointment appointment, Authentication authentication) {
        String currentEmail = authentication.getName();
        User currentUser = userService.findByEmail(currentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Текущий пользователь не найден"));

        if (currentUser.getRole().name().equals("CUSTOMER")) {
            appointment.setCustomerId(currentUser.getId());
        }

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