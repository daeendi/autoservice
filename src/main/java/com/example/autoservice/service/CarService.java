package com.example.autoservice.service;

import com.example.autoservice.exception.BusinessLogicException;
import com.example.autoservice.exception.ResourceNotFoundException;
import com.example.autoservice.model.Car;
import com.example.autoservice.model.User;
import com.example.autoservice.model.UserRole;
import com.example.autoservice.repository.CarRepository;
import com.example.autoservice.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class CarService {

    private final CarRepository carRepository;
    private final UserRepository userRepository;

    public CarService(CarRepository carRepository, UserRepository userRepository) {
        this.carRepository = carRepository;
        this.userRepository = userRepository;
    }

    public Car addCar(Car car) {
        User owner = userRepository.findById(car.getOwnerId())
                .orElseThrow(() -> new ResourceNotFoundException("Владелец с ID " + car.getOwnerId() + " не найден"));
        if (owner.getRole() != UserRole.CUSTOMER) {
            throw new BusinessLogicException("Автомобиль может принадлежать только клиенту");
        }
        if (car.getVin() == null || car.getVin().length() != 17) {
            throw new BusinessLogicException("VIN должен содержать 17 символов");
        }
        if (carRepository.findByVin(car.getVin()).isPresent()) {
            throw new BusinessLogicException("Автомобиль с таким VIN уже существует");
        }
        return carRepository.save(car);
    }

    public Optional<Car> findById(Long id) {
        return carRepository.findById(id);
    }

    public List<Car> findByOwner(Long ownerId) {
        return carRepository.findByOwnerId(ownerId);
    }

    public Optional<Car> findByVin(String vin) {
        return carRepository.findByVin(vin);
    }

    public List<Car> findByBrand(String brand) {
        return carRepository.findByBrand(brand);
    }

    public List<Car> findAll() {
        return carRepository.findAll();
    }

    public void delete(Long id) {
        if (!carRepository.existsById(id)) {
            throw new ResourceNotFoundException("Автомобиль с ID " + id + " не найден");
        }
        carRepository.deleteById(id);
    }
    public Car update(Long id, Car updated) {
        Car existing = carRepository.findById(id)
                .orElseThrow(() -> new com.example.autoservice.exception.ResourceNotFoundException("Автомобиль с ID " + id + " не найден"));
        existing.setVin(updated.getVin());
        existing.setBrand(updated.getBrand());
        existing.setModel(updated.getModel());
        existing.setYear(updated.getYear());
        existing.setOwnerId(updated.getOwnerId());
        return carRepository.save(existing);
    }
}