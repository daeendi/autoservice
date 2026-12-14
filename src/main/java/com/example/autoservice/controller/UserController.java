package com.example.autoservice.controller;

import com.example.autoservice.exception.ResourceNotFoundException;
import com.example.autoservice.model.*;
import com.example.autoservice.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<User> getAll() {
        return userService.findAll();
    }

    @GetMapping("/{id}")
    public User getById(@PathVariable Long id) {
        return userService.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь с ID " + id + " не найден"));
    }

    @PostMapping("/customers")
    public CustomerUser createCustomer(@RequestBody CustomerUser customer) {
        customer.setRole(UserRole.CUSTOMER);
        customer.setPassword(passwordEncoder.encode("default123")); // Пароль по умолчанию
        return (CustomerUser) userService.register(customer);
    }

    @PostMapping("/admins")
    public AdminUser createAdmin(@RequestBody AdminUser admin) {
        admin.setRole(UserRole.ADMIN);
        admin.setPassword(passwordEncoder.encode("default123"));
        return (AdminUser) userService.register(admin);
    }

    @PostMapping("/managers")
    public ManagerUser createManager(@RequestBody ManagerUser manager) {
        manager.setRole(UserRole.MANAGER);
        manager.setPassword(passwordEncoder.encode("default123"));
        return (ManagerUser) userService.register(manager);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable Long id) {
        userService.delete(id);
    }
}