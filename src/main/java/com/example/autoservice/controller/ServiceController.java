package com.example.autoservice.controller;

import com.example.autoservice.model.CarServiceItem;
import com.example.autoservice.service.ServiceCatalogService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/services")
public class ServiceController {

    private final ServiceCatalogService serviceCatalogService;

    public ServiceController(ServiceCatalogService serviceCatalogService) {
        this.serviceCatalogService = serviceCatalogService;
    }

    @GetMapping
    public List<CarServiceItem> getAll() {
        return serviceCatalogService.findAll();
    }

    @GetMapping("/{id}")
    public CarServiceItem getById(@PathVariable Long id) {
        return serviceCatalogService.findById(id);
    }

    @PostMapping
    public CarServiceItem create(@RequestBody CarServiceItem item) {
        return serviceCatalogService.addService(item);
    }
}