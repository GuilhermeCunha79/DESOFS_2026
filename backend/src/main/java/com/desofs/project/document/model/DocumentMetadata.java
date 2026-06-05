package com.desofs.project.document.model;

public record DocumentMetadata(String filename, String filepath, String contentType, long size) {

    private static final int MAX_FILENAME_LENGTH = 255;
    private static final int MAX_FILEPATH_LENGTH = 500;
    private static final int MAX_CONTENT_TYPE_LENGTH = 100;

    public DocumentMetadata {
        filename = normalizeRequired(filename, "Document filename", MAX_FILENAME_LENGTH);
        filepath = normalizeRequired(filepath, "Document filepath", MAX_FILEPATH_LENGTH);
        contentType = normalizeOptional(contentType, "Document content type", MAX_CONTENT_TYPE_LENGTH);

        if (filename.contains("/") || filename.contains("\\") || ".".equals(filename) || "..".equals(filename)) {
            throw new IllegalArgumentException("Document filename cannot contain path segments");
        }
        if (size < 0) {
            throw new IllegalArgumentException("Document size cannot be negative");
        }
    }

    public static DocumentMetadata of(String filename, String filepath, String contentType, Long size) {
        if (size == null) {
            throw new IllegalArgumentException("Document size is required");
        }
        return new DocumentMetadata(filename, filepath, contentType, size);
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
