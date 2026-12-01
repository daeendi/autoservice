package com.example.autoservice.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Entity
@DiscriminatorValue("CUSTOMER")
@Data
@NoArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CustomerUser extends User {

    @Override
    public String getDescription() {
        return "Клиент";
    }
}