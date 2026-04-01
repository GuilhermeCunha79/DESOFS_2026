package com.desofs.project.department.repositories;

import com.desofs.project.department.model.Department;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DepartmentRepository {
    Optional<Department> findByName(String name);
    boolean existsByName(String name);
    Department save(Department department);
    List<Department> findAll();
    Optional<Department> findById(UUID id);
    void delete(Department department);
    void deleteAll();
}
