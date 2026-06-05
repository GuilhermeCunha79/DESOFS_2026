package com.desofs.project.audit.model;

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
        action = normalizeRequired(action, "Audit action", MAX_ACTION_LENGTH);
        entityType = normalizeRequired(entityType, "Audit entity type", MAX_ENTITY_TYPE_LENGTH);
        entityId = normalizeRequired(entityId, "Audit target id", MAX_ENTITY_ID_LENGTH);
        if (userId == null) {
            throw new IllegalArgumentException("Audit actor is required");
        }
        details = normalizeOptional(details, "Audit details", MAX_DETAILS_LENGTH);
        if (timestamp == null) {
            throw new IllegalArgumentException("Audit timestamp is required");
        }
    }

    public static AuditFields create(String action, String entityType, String entityId, UUID userId, String details) {
        return new AuditFields(action, entityType, entityId, userId, details, LocalDateTime.now());
    }

    private static String normalizeRequired(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " is required");
        }

        String normalized = value.trim();
        validateLength(normalized, fieldName, maxLength);
        validateNoControlCharacters(normalized, fieldName);
        return normalized;
    }

    private static String normalizeOptional(String value, String fieldName, int maxLength) {
        if (value == null || value.isBlank()) {
            return null;
        }

        String normalized = value.trim();
        validateLength(normalized, fieldName, maxLength);
        validateNoControlCharacters(normalized, fieldName);
        return normalized;
    }

    private static void validateLength(String value, String fieldName, int maxLength) {
        if (value.length() > maxLength) {
            throw new IllegalArgumentException(fieldName + " cannot exceed " + maxLength + " characters");
        }
    }

    private static void validateNoControlCharacters(String value, String fieldName) {
        if (value.chars().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException(fieldName + " contains invalid characters");
        }
    }
}
