package com.desofs.project.document.services;

public record DocumentDownload(byte[] content, String contentType, String filename) {
}
