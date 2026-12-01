package com.example.autoservice.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("ADMIN")
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class AdminUser extends User {

    @Column(name = "access_level")
    private String accessLevel;

    @Override
    public String getDescription() {
        return "Администратор с уровнем доступа: " + accessLevel;
    }
}