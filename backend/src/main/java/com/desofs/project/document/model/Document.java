package com.desofs.project.document.model;

import com.desofs.project.department.model.Department;
import com.desofs.project.user.model.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Document {
    private UUID id;
    private String filename;
    private String filepath;
    private String contentType;
    private long size;
    private User owner;
    private Department department;
    @Builder.Default
    private LocalDateTime createdAt = LocalDateTime.now();
}
