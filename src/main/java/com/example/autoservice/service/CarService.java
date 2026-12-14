package com.example.autoservice.service;

import com.example.autoservice.exception.BusinessLogicException;
import com.example.autoservice.exception.ResourceNotFoundException;
import com.example.autoservice.model.Car;
import com.example.autoservice.model.User;
import com.example.autoservice.model.UserRole;
import com.example.autoservice.repository.CarRepository;
import com.example.autoservice.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CarService {

    private static final Logger log = LoggerFactory.getLogger(CarService.class);

    private final CarRepository carRepository;
    private final UserRepository userRepository;

    public CarService(CarRepository carRepository, UserRepository userRepository) {
        this.carRepository = carRepository;
        this.userRepository = userRepository;
    }

    public Car addCar(Car car) {
        log.info("Попытка добавления автомобиля с VIN: {}", car.getVin());

        User owner = userRepository.findById(car.getOwnerId())
                .orElseThrow(() -> {
                    log.error("Владелец с ID {} не найден", car.getOwnerId());
                    return new ResourceNotFoundException("Владелец с ID " + car.getOwnerId() + " не найден");
                });

        if (owner.getRole() != UserRole.CUSTOMER) {
            log.warn("Добавление отклонено: владелец с ID {} не является клиентом", owner.getId());
            throw new BusinessLogicException("Автомобиль может принадлежать только клиенту");
        }

        if (car.getVin() == null || car.getVin().length() != 17) {
            log.warn("Добавление отклонено: VIN '{}' не соответствует 17 символам", car.getVin());
            throw new BusinessLogicException("VIN должен содержать 17 символов");
        }

        if (carRepository.findByVin(car.getVin()).isPresent()) {
            log.warn("Добавление отклонено: автомобиль с VIN {} уже существует", car.getVin());
            throw new BusinessLogicException("Автомобиль с таким VIN уже существует");
        }

        Car saved = carRepository.save(car);
        log.info("Автомобиль успешно добавлен с ID: {}", saved.getId());
        return saved;
    }

    public Car update(Long id, Car updated) {
        log.info("Попытка обновления автомобиля с ID: {}", id);
        Car existing = carRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Обновление невозможно: автомобиль с ID {} не найден", id);
                    return new ResourceNotFoundException("Автомобиль с ID " + id + " не найден");
                });
        existing.setVin(updated.getVin());
        existing.setBrand(updated.getBrand());
        existing.setModel(updated.getModel());
        existing.setYear(updated.getYear());
        existing.setOwnerId(updated.getOwnerId());
        Car saved = carRepository.save(existing);
        log.info("Автомобиль с ID {} успешно обновлён", id);
        return saved;
    }

    public Optional<Car> findById(Long id) {
        log.debug("Поиск автомобиля по ID: {}", id);
        return carRepository.findById(id);
    }

    public List<Car> findByOwner(Long ownerId) {
        log.info("Запрос автомобилей владельца с ID: {}", ownerId);
        return carRepository.findByOwnerId(ownerId);
    }

    public Optional<Car> findByVin(String vin) {
        log.info("Поиск автомобиля по VIN: {}", vin);
        return carRepository.findByVin(vin);
    }

    public List<Car> findByBrand(String brand) {
        log.info("Запрос автомобилей по марке: {}", brand);
        return carRepository.findByBrand(brand);
    }

    public List<Car> findAll() {
        log.info("Запрос списка всех автомобилей");
        return carRepository.findAll();
    }

    public void delete(Long id) {
        log.info("Попытка удаления автомобиля с ID: {}", id);
        if (!carRepository.existsById(id)) {
            log.error("Удаление невозможно: автомобиль с ID {} не найден", id);
            throw new ResourceNotFoundException("Автомобиль с ID " + id + " не найден");
        }
        carRepository.deleteById(id);
        log.info("Автомобиль с ID {} успешно удалён", id);
    }
}