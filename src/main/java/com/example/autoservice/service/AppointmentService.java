package com.example.autoservice.service;

import com.example.autoservice.model.*;
import com.example.autoservice.repository.AppointmentRepository;
import com.example.autoservice.repository.CarRepository;
import com.example.autoservice.repository.ServiceRepository;
import com.example.autoservice.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private final AppointmentRepository appointmentRepository;
    private final UserRepository userRepository;
    private final CarRepository carRepository;
    private final ServiceRepository serviceRepository;

    public AppointmentService(AppointmentRepository appointmentRepository,
                              UserRepository userRepository,
                              CarRepository carRepository,
                              ServiceRepository serviceRepository) {
        this.appointmentRepository = appointmentRepository;
        this.userRepository = userRepository;
        this.carRepository = carRepository;
        this.serviceRepository = serviceRepository;
    }

    public Appointment create(Long customerId, Long carId, Long serviceItemId,
                              Long mechanicId, LocalDateTime when) {
        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> new IllegalArgumentException("Клиент не найден"));
        if (!(customer instanceof CustomerUser)) {
            throw new IllegalStateException("Заявку может создавать только клиент");
        }

        Car car = carRepository.findById(carId)
                .orElseThrow(() -> new IllegalArgumentException("Автомобиль не найден"));
        if (!car.getOwnerId().equals(customerId)) {
            throw new IllegalStateException("Автомобиль не принадлежит клиенту");
        }

        CarServiceItem item = serviceRepository.findById(serviceItemId)
                .orElseThrow(() -> new IllegalArgumentException("Услуга не найдена"));

        User mechanic = userRepository.findById(mechanicId)
                .orElseThrow(() -> new IllegalArgumentException("Мастер не найден"));
        if (!(mechanic instanceof MechanicUser)) {
            throw new IllegalStateException("Выбранный пользователь не является мастером");
        }

        if (when.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Нельзя записаться на прошедшее время");
        }

        Appointment appointment = new Appointment(null, customerId, carId, serviceItemId,
                mechanicId, when, Appointment.Status.NEW);
        return appointmentRepository.save(appointment);
    }

    public List<Appointment> findAll() {
        return appointmentRepository.findAll();
    }

    public List<Appointment> findByCustomer(Long customerId) {
        return appointmentRepository.findByCustomerId(customerId);
    }

    public Optional<Appointment> findById(Long id) {
        return appointmentRepository.findById(id);
    }

    public List<Appointment> findByMechanic(Long mechanicId) {
        return appointmentRepository.findByMechanicId(mechanicId);
    }

    public boolean cancel(Long id) {
        Optional<Appointment> opt = appointmentRepository.findById(id);
        if (opt.isEmpty()) {
            return false;
        }
        Appointment a = opt.get();
        a.setStatus(Appointment.Status.CANCELLED);
        appointmentRepository.save(a);
        return true;
    }
}