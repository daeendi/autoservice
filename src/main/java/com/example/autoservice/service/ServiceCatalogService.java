package com.example.autoservice.service;

import com.example.autoservice.exception.BusinessLogicException;
import com.example.autoservice.exception.ResourceNotFoundException;
import com.example.autoservice.model.CarServiceItem;
import com.example.autoservice.repository.ServiceRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class ServiceCatalogService {

    private static final Logger log = LoggerFactory.getLogger(ServiceCatalogService.class);

    private final ServiceRepository serviceRepository;

    public ServiceCatalogService(ServiceRepository serviceRepository) {
        this.serviceRepository = serviceRepository;
    }

    public CarServiceItem addService(CarServiceItem item) {
        log.info("Попытка добавления услуги: {}", item.getName());

        if (item.getPrice() == null || item.getPrice().compareTo(BigDecimal.ZERO) < 0) {
            log.warn("Добавление отклонено: цена не может быть отрицательной");
            throw new BusinessLogicException("Цена не может быть отрицательной");
        }

        CarServiceItem saved = serviceRepository.save(item);
        log.info("Услуга '{}' успешно добавлена с ID: {}", saved.getName(), saved.getId());
        return saved;
    }

    public List<CarServiceItem> findAll() {
        log.info("Запрос списка всех услуг");
        return serviceRepository.findAll();
    }

    public CarServiceItem findById(Long id) {
        log.debug("Поиск услуги по ID: {}", id);
        return serviceRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Услуга с ID {} не найдена", id);
                    return new ResourceNotFoundException("Услуга с ID " + id + " не найдена");
                });
    }
}