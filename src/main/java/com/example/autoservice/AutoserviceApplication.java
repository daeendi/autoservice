package com.example.autoservice;

import org.springframework.context.annotation.Profile;
import com.example.autoservice.model.*;
import com.example.autoservice.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@SpringBootApplication
public class AutoserviceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AutoserviceApplication.class, args);
    }

    @Bean
    @Profile("!test")
    public CommandLineRunner demo(UserService userService,
                                  CarService carService,
                                  ServiceCatalogService catalogService,
                                  AppointmentService appointmentService,
                                  PasswordEncoder passwordEncoder) {
        return args -> {
            if (!userService.findAll().isEmpty()) return;

            AdminUser admin = new AdminUser();
            admin.setName("Иван Админов");
            admin.setEmail("admin@autoservice.ru");
            admin.setRole(UserRole.ADMIN);
            admin.setAccessLevel("FULL");
            admin.setPassword(passwordEncoder.encode("admin123"));
            userService.register(admin);

            ManagerUser manager = new ManagerUser();
            manager.setName("Пётр Менеджеров");
            manager.setEmail("manager@autoservice.ru");
            manager.setRole(UserRole.MANAGER);
            manager.setDepartment("Ремонтный цех");
            manager.setPassword(passwordEncoder.encode("manager123"));
            userService.register(manager);

            CustomerUser customer = new CustomerUser();
            customer.setName("Сидор Клиентов");
            customer.setEmail("customer@mail.ru");
            customer.setRole(UserRole.CUSTOMER);
            customer.setPassword(passwordEncoder.encode("customer123"));
            userService.register(customer);

            MechanicUser mechanic = new MechanicUser();
            mechanic.setName("Мастер Иван");
            mechanic.setEmail("master@autoservice.ru");
            mechanic.setRole(UserRole.MECHANIC);
            mechanic.setSpecialization("Двигатели");
            mechanic.setPassword(passwordEncoder.encode("master123"));
            userService.register(mechanic);
        };
    }
}