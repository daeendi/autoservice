package com.example.autoservice.repository;

import com.example.autoservice.model.CarServiceItem;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ServiceRepository extends JpaRepository<CarServiceItem, Long> {
    Optional<CarServiceItem> findByName(String name);
}