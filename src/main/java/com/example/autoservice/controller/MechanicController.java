package com.example.autoservice.controller;

import com.example.autoservice.exception.ResourceNotFoundException;
import com.example.autoservice.model.MechanicUser;
import com.example.autoservice.model.UserRole;
import com.example.autoservice.service.UserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mechanics")
public class MechanicController {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;

    public MechanicController(UserService userService, PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping
    public List<MechanicUser> getAll() {
        return userService.findByRole(UserRole.MECHANIC).stream()
                .filter(u -> u instanceof MechanicUser)
                .map(u -> (MechanicUser) u)
                .toList();
    }

    @PostMapping
    public MechanicUser create(@RequestBody MechanicUser mechanic) {
        mechanic.setRole(UserRole.MECHANIC);
        mechanic.setPassword(passwordEncoder.encode("default123"));
        return (MechanicUser) userService.register(mechanic);
    }

    @GetMapping("/{id}")
    public MechanicUser getById(@PathVariable Long id) {
        return userService.findById(id)
                .filter(u -> u instanceof MechanicUser)
                .map(u -> (MechanicUser) u)
                .orElseThrow(() -> new ResourceNotFoundException("Мастер с ID " + id + " не найден"));
    }
}