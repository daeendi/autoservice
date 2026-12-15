package com.example.autoservice.controller;

import org.springframework.test.context.ActiveProfiles;
import org.springframework.context.annotation.Import;
import com.example.autoservice.config.SecurityConfig;
import com.example.autoservice.model.CustomerUser;
import com.example.autoservice.model.UserRole;
import com.example.autoservice.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@Import(SecurityConfig.class)
@WithMockUser(roles = "ADMIN")
@ActiveProfiles("test")
public class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @Test
    void shouldReturnAllUsers() throws Exception {
        CustomerUser customer = new CustomerUser();
        customer.setId(1L);
        customer.setName("Тест Клиент");
        customer.setEmail("test@mail.ru");
        customer.setRole(UserRole.CUSTOMER);

        given(userService.findAll()).willReturn(List.of(customer));

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("Тест Клиент"))
                .andExpect(jsonPath("$[0].email").value("test@mail.ru"));
    }
}