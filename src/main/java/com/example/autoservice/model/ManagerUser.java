package com.example.autoservice.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("MANAGER")
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class ManagerUser extends User {

    private String department;

    @Override
    public String getDescription() {
        return "Менеджер отдела: " + department;
    }
}