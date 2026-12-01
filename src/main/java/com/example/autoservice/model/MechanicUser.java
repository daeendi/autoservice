package com.example.autoservice.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("MECHANIC")
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class MechanicUser extends User {

    @Column(name = "specialization")
    private String specialization;

    @Override
    public String getDescription() {
        return "Мастер по специальности: " + specialization;
    }
}