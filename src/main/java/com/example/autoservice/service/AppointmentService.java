package com.example.autoservice.service;

import com.example.autoservice.exception.BusinessLogicException;
import com.example.autoservice.exception.ResourceNotFoundException;
import com.example.autoservice.model.*;
import com.example.autoservice.repository.AppointmentRepository;
import com.example.autoservice.repository.CarRepository;
import com.example.autoservice.repository.ServiceRepository;
import com.example.autoservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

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
        log.info("Попытка создания заявки: клиент ID={}, машина ID={}, услуга ID={}, мастер ID={}",
                customerId, carId, serviceItemId, mechanicId);

        User customer = userRepository.findById(customerId)
                .orElseThrow(() -> {
                    log.error("Клиент с ID {} не найден", customerId);
                    return new ResourceNotFoundException("Клиент с ID " + customerId + " не найден");
                });
        if (!(customer instanceof CustomerUser)) {
            log.warn("Создание отклонено: пользователь с ID {} не является клиентом", customerId);
            throw new BusinessLogicException("Заявку может создавать только клиент");
        }

        Car car = carRepository.findById(carId)
                .orElseThrow(() -> {
                    log.error("Автомобиль с ID {} не найден", carId);
                    return new ResourceNotFoundException("Автомобиль с ID " + carId + " не найден");
                });
        if (!car.getOwnerId().equals(customerId)) {
            log.warn("Создание отклонено: автомобиль ID {} не принадлежит клиенту ID {}", carId, customerId);
            throw new BusinessLogicException("Автомобиль не принадлежит клиенту");
        }

        CarServiceItem item = serviceRepository.findById(serviceItemId)
                .orElseThrow(() -> {
                    log.error("Услуга с ID {} не найдена", serviceItemId);
                    return new ResourceNotFoundException("Услуга с ID " + serviceItemId + " не найдена");
                });

        User mechanic = userRepository.findById(mechanicId)
                .orElseThrow(() -> {
                    log.error("Мастер с ID {} не найден", mechanicId);
                    return new ResourceNotFoundException("Мастер с ID " + mechanicId + " не найден");
                });
        if (!(mechanic instanceof MechanicUser)) {
            log.warn("Создание отклонено: пользователь с ID {} не является мастером", mechanicId);
            throw new BusinessLogicException("Выбранный пользователь не является мастером");
        }

        if (when.isBefore(LocalDateTime.now())) {
            log.warn("Создание отклонено: дата {} находится в прошлом", when);
            throw new BusinessLogicException("Нельзя записаться на прошедшее время");
        }

        Appointment appointment = new Appointment(null, customerId, carId, serviceItemId,
                mechanicId, when, Appointment.Status.NEW);
        Appointment saved = appointmentRepository.save(appointment);
        log.info("Заявка успешно создана с ID: {}", saved.getId());
        return saved;
    }

    public List<Appointment> findAll() {
        log.info("Запрос списка всех заявок");
        return appointmentRepository.findAll();
    }

    public List<Appointment> findByCustomer(Long customerId) {
        log.info("Запрос заявок клиента с ID: {}", customerId);
        return appointmentRepository.findByCustomerId(customerId);
    }

    public List<Appointment> findByMechanic(Long mechanicId) {
        log.info("Запрос заявок мастера с ID: {}", mechanicId);
        return appointmentRepository.findByMechanicId(mechanicId);
    }

    public Optional<Appointment> findById(Long id) {
        log.debug("Поиск заявки по ID: {}", id);
        return appointmentRepository.findById(id);
    }

    public boolean cancel(Long id) {
        log.info("Попытка отмены заявки с ID: {}", id);
        Optional<Appointment> opt = appointmentRepository.findById(id);
        if (opt.isEmpty()) {
            log.error("Отмена невозможна: заявка с ID {} не найдена", id);
            throw new ResourceNotFoundException("Заявка с ID " + id + " не найдена");
        }
        Appointment a = opt.get();
        a.setStatus(Appointment.Status.CANCELLED);
        appointmentRepository.save(a);
        log.info("Заявка с ID {} успешно отменена", id);
        return true;
    }
}