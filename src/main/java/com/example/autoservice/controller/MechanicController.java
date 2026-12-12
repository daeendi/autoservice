package com.example.autoservice.controller;

import com.example.autoservice.model.MechanicUser;
import com.example.autoservice.model.UserRole;
import com.example.autoservice.service.UserService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mechanics")
public class MechanicController {

    private final UserService userService;

    public MechanicController(UserService userService) {
        this.userService = userService;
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
        return (MechanicUser) userService.register(mechanic);
    }
}