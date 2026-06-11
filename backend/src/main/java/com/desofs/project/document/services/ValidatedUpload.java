package com.desofs.project.document.services;

public record ValidatedUpload(byte[] content, String detectedContentType) {
}