package com.desofs.project.audit.model;

import com.desofs.project.shared.validation.BoundedText;

import java.time.LocalDateTime;
import java.util.UUID;

public record AuditFields(
        String action,
        String entityType,
        String entityId,
        UUID userId,
        String details,
        LocalDateTime timestamp) {

    private static final int MAX_ACTION_LENGTH = 100;
    private static final int MAX_ENTITY_TYPE_LENGTH = 100;
    private static final int MAX_ENTITY_ID_LENGTH = 255;
    private static final int MAX_DETAILS_LENGTH = 2_000;

    public AuditFields {
        action = BoundedText.required(action, "Audit action", MAX_ACTION_LENGTH);
        entityType = BoundedText.required(entityType, "Audit entity type", MAX_ENTITY_TYPE_LENGTH);
        entityId = BoundedText.required(entityId, "Audit target id", MAX_ENTITY_ID_LENGTH);
        if (userId == null) {
            throw new IllegalArgumentException("Audit actor is required");
        }
        details = BoundedText.optional(details, "Audit details", MAX_DETAILS_LENGTH);
        if (timestamp == null) {
            throw new IllegalArgumentException("Audit timestamp is required");
        }
    }

    public static AuditFields create(String action, String entityType, String entityId, UUID userId, String details) {
        return new AuditFields(action, entityType, entityId, userId, details, LocalDateTime.now());
    }
}
