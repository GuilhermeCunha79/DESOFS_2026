package com.desofs.project.department.model;

import com.desofs.project.user.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Department {
    private UUID id;
    private String name;
    private String description;
    @Builder.Default
    private Set<User> managers = new HashSet<>();
    private UUID createdBy;
    private UUID updatedBy;
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
    private LocalDateTime updatedAt;
}
