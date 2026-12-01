package com.example.autoservice;

import com.example.autoservice.model.*;
import com.example.autoservice.service.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;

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
                                  AppointmentService appointmentService) {
        return args -> {
            if (!userService.findAll().isEmpty()) {
                System.out.println("Демо-данные уже существуют в базе. Пропускаем инициализацию.");
                return;
            }
            AdminUser admin = new AdminUser();
            admin.setName("Иван Админов");
            admin.setEmail("admin@autoservice.ru");
            admin.setRole(UserRole.ADMIN);
            admin.setAccessLevel("FULL");
            userService.register(admin);


            ManagerUser manager = new ManagerUser();
            manager.setName("Пётр Менеджеров");
            manager.setEmail("manager@autoservice.ru");
            manager.setRole(UserRole.MANAGER);
            manager.setDepartment("Ремонтный цех");
            userService.register(manager);


            CustomerUser customer = new CustomerUser();
            customer.setName("Сидор Клиентов");
            customer.setEmail("customer@mail.ru");
            customer.setRole(UserRole.CUSTOMER);
            userService.register(customer);


            MechanicUser mechanic = new MechanicUser();
            mechanic.setName("Мастер Иван");
            mechanic.setEmail("master@autoservice.ru");
            mechanic.setRole(UserRole.MECHANIC);
            mechanic.setSpecialization("Двигатели");
            userService.register(mechanic);


            Car car = new Car();
            car.setVin("XTA211500A1234567");
            car.setBrand("Lada");
            car.setModel("Vesta");
            car.setYear(2021);
            car.setOwnerId(customer.getId());
            carService.addCar(car);


            CarServiceItem oilChange = new CarServiceItem();
            oilChange.setName("Замена масла");
            oilChange.setDescription("Замена моторного масла");
            oilChange.setPrice(new BigDecimal("2500.00"));
            oilChange.setDurationMinutes(45);
            catalogService.addService(oilChange);


            Appointment a1 = appointmentService.create(
                    customer.getId(),
                    car.getId(),
                    oilChange.getId(),
                    mechanic.getId(),
                    LocalDateTime.now().plusDays(1)
            );

            System.out.println("=== ПОЛЬЗОВАТЕЛИ ===");
            System.out.println(userService.findAll());
            System.out.println("=== МАСТЕРА ===");
            System.out.println(userService.findByRole(UserRole.MECHANIC));
            System.out.println("=== ЗАЯВКИ ===");
            System.out.println(appointmentService.findAll());
        };
    }
}