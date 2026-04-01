package com.desofs.project.department.controller;

import com.desofs.project.config.JwtService;
import com.desofs.project.department.dtos.DepartmentRequest;
import com.desofs.project.department.model.Department;
import com.desofs.project.department.repositories.DepartmentRepository;
import com.desofs.project.user.model.Role;
import com.desofs.project.user.model.User;
import com.desofs.project.user.repositories.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Set;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class DepartmentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private DepartmentRepository departmentRepository;

    @Autowired
    private JwtService jwtService;

    private User admin;
    private User manager;
    private User user;

    @BeforeEach
    void setup() {
        departmentRepository.deleteAll();
        userRepository.deleteAll();

        admin = userRepository.save(User.builder()
                .username("admin_dep")
                .email("admin_dep@example.com")
                .password("$2a$10$7sD4G4YDYv6J8r5EqP8GXul8mgxXp95LQn9rj7XOxQw4AiVC6YQ7G")
                .role(Role.ADMIN)
                .build());

        manager = userRepository.save(User.builder()
                .username("manager_dep")
                .email("manager_dep@example.com")
                .password("$2a$10$7sD4G4YDYv6J8r5EqP8GXul8mgxXp95LQn9rj7XOxQw4AiVC6YQ7G")
                .role(Role.MANAGER)
                .build());

        user = userRepository.save(User.builder()
                .username("user_dep")
                .email("user_dep@example.com")
                .password("$2a$10$7sD4G4YDYv6J8r5EqP8GXul8mgxXp95LQn9rj7XOxQw4AiVC6YQ7G")
                .role(Role.USER)
                .build());
    }

    @Test
    void user_CanListAndGetDepartments_AndJoinDepartment() throws Exception {
        Department department = departmentRepository.save(Department.builder()
                .name("QA")
                .description("Quality")
                .createdBy(admin.getId())
                .updatedBy(admin.getId())
                .managers(Set.of(manager))
                .build());

        String userToken = jwtService.generateToken(toUserDetails(user));

        mockMvc.perform(get("/api/departments")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].name").value("QA"));

        mockMvc.perform(get("/api/departments/" + department.getId())
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("QA"));

        mockMvc.perform(post("/api/departments/" + department.getId() + "/join")
                        .header("Authorization", "Bearer " + userToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(department.getId().toString()));
    }

    @Test
    void manager_CannotUpdateDepartmentTheyDoNotManage() throws Exception {
        Department department = departmentRepository.save(Department.builder()
                .name("Finance")
                .description("Finance Dept")
                .createdBy(admin.getId())
                .updatedBy(admin.getId())
                .managers(Set.of(admin))
                .build());

        String managerToken = jwtService.generateToken(toUserDetails(manager));

        DepartmentRequest updateRequest = new DepartmentRequest("Finance", "Updated", Set.of(manager.getId()));

        mockMvc.perform(put("/api/departments/" + department.getId())
                        .header("Authorization", "Bearer " + managerToken)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(updateRequest)))
                .andExpect(status().isForbidden());
    }

    private UserDetails toUserDetails(User user) {
        return org.springframework.security.core.userdetails.User.withUsername(user.getUsername())
                .password(user.getPassword())
                .authorities("ROLE_" + user.getRole().name())
                .build();
    }
}
