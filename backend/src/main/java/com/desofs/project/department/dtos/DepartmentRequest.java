package com.desofs.project.department.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DepartmentRequest {
    @NotBlank
    @Size(max = 100)
    private String name;
    @Size(max = 1000)
    private String description;
    @Size(max = 100)
    private Set<UUID> managerIds;
}
