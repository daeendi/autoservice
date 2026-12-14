package com.example.autoservice.controller;

import com.example.autoservice.exception.ResourceNotFoundException;
import com.example.autoservice.model.Car;
import com.example.autoservice.model.User;
import com.example.autoservice.service.CarService;
import com.example.autoservice.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cars")
public class CarController {

    private final CarService carService;
    private final UserService userService;

    public CarController(CarService carService, UserService userService) {
        this.carService = carService;
        this.userService = userService;
    }

    @GetMapping
    public List<Car> getAll() {
        return carService.findAll();
    }

    @GetMapping("/{id}")
    public Car getById(@PathVariable Long id) {
        return carService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Автомобиль с ID " + id + " не найден"));
    }

    @PostMapping
    public Car create(@RequestBody Car car, Authentication authentication) {
        String currentEmail = authentication.getName();
        User currentUser = userService.findByEmail(currentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Текущий пользователь не найден"));

        if (currentUser.getRole().name().equals("CUSTOMER")) {
            car.setOwnerId(currentUser.getId());
        }

        return carService.addCar(car);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        carService.delete(id);
    }

    @GetMapping("/search")
    public List<Car> searchByBrand(@RequestParam String brand) {
        return carService.findByBrand(brand);
    }

    @PutMapping("/{id}")
    public Car update(@PathVariable Long id, @RequestBody Car car) {
        return carService.update(id, car);
    }
}