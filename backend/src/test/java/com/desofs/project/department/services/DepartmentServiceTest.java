package com.desofs.project.department.services;

import com.desofs.project.audit.services.IAuditService;
import com.desofs.project.department.dtos.DepartmentDto;
import com.desofs.project.department.dtos.DepartmentRequest;
import com.desofs.project.department.mapper.DepartmentDtoMapper;
import com.desofs.project.department.model.Department;
import com.desofs.project.department.repositories.DepartmentRepository;
import com.desofs.project.user.model.Role;
import com.desofs.project.user.model.User;
import com.desofs.project.user.repositories.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.access.AccessDeniedException;

import java.util.Optional;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anySet;
import static org.mockito.ArgumentMatchers.contains;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DepartmentServiceTest {

    @Mock
    private DepartmentRepository departmentRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private IAuditService auditService;

    @Mock
    private DepartmentDtoMapper departmentDtoMapper;

    @InjectMocks
    private DepartmentService departmentService;

    private User managerUser;
    private Department department;

    @BeforeEach
    void setUp() {
        managerUser = User.builder()
                .id(UUID.randomUUID())
                .username("manager1")
                .email("manager@example.com")
                .password("pwd")
                .role(Role.MANAGER)
                .build();

        department = Department.builder()
                .id(UUID.randomUUID())
                .name("Engineering")
                .description("Eng")
                .createdBy(managerUser.getId())
                .managers(Set.of(managerUser))
                .build();
    }

    @Test
    void create_AsManagerWithoutManagerIds_AddsCurrentManager() {
        DepartmentRequest request = new DepartmentRequest("Engineering", "Eng", null);

        when(userRepository.findByUsername("manager1")).thenReturn(Optional.of(managerUser));
        when(departmentRepository.existsByName("Engineering")).thenReturn(false);
        when(departmentRepository.save(any(Department.class))).thenReturn(department);
        when(userRepository.findAll()).thenReturn(List.of(managerUser));
        when(departmentDtoMapper.toDto(eq(department), anySet())).thenReturn(DepartmentDto.builder()
                .id(department.getId())
                .name("Engineering")
                .managers(Set.of())
                .build());

        DepartmentDto result = departmentService.create(request, "manager1");

        assertThat(result.getName()).isEqualTo("Engineering");
        assertThat(result.getManagers()).isNotNull();
        verify(auditService).log(eq("CREATE"), eq("Department"), eq(department.getId().toString()),
                eq(managerUser.getId()), contains("Engineering"));
    }

    @Test
    void joinDepartment_AddsMembershipToUser() {
        User normalUser = User.builder()
                .id(UUID.randomUUID())
                .username("user1")
                .email("user1@example.com")
                .password("pwd")
                .role(Role.USER)
                .build();

        when(userRepository.findByUsername("user1")).thenReturn(Optional.of(normalUser));
        when(departmentRepository.findById(department.getId())).thenReturn(Optional.of(department));
        when(userRepository.findAll()).thenReturn(List.of(normalUser));
        when(departmentDtoMapper.toDto(eq(department), anySet())).thenReturn(DepartmentDto.builder().id(department.getId()).name(department.getName()).build());

        DepartmentDto result = departmentService.joinDepartment(department.getId(), "user1");

        assertThat(result.getId()).isEqualTo(department.getId());
        verify(userRepository).save(normalUser);
        verify(auditService).log(eq("JOIN"), eq("Department"), eq(department.getId().toString()),
                eq(normalUser.getId()), contains("Engineering"));
    }

    @Test
    void update_AsNonManagerOfDepartment_ThrowsSecurityException() {
        User otherManager = User.builder()
                .id(UUID.randomUUID())
                .username("manager2")
                .email("manager2@example.com")
                .password("pwd")
                .role(Role.MANAGER)
                .build();

        DepartmentRequest request = new DepartmentRequest("Engineering", "Updated", Set.of(otherManager.getId()));

        when(userRepository.findByUsername("manager2")).thenReturn(Optional.of(otherManager));
        when(departmentRepository.findById(department.getId())).thenReturn(Optional.of(department));

        assertThatThrownBy(() -> departmentService.update(department.getId(), request, "manager2"))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("Access denied");
    }
}
