package com.desofs.project.audit.model;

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
public class AuditLog {
    private UUID id;
    private String action;
    private String entityType;
    private String entityId;
    private UUID userId;
    private String details;
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();
}
