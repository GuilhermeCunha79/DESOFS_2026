package com.desofs.project.infrastructure.filesystem;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.test.util.ReflectionTestUtils;

import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FileStorageServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void createStorageDirectory_WhenPathTraversalDetected_ThrowsSecurityException() {
        FileStorageService service = createService();
        Path outside = tempDir.resolve("..").resolve("outside");

        assertThatThrownBy(() -> service.createStorageDirectory(outside.toString()))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Path traversal attempt detected");
    }

    @Test
    void storeFile_WhenFilenameTraversalDetected_ThrowsSecurityException() {
        FileStorageService service = createService();

        assertThatThrownBy(() -> service.storeFile(tempDir.toString(), "../evil.txt", "data".getBytes()))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Path traversal attempt detected in filename");
    }

    @Test
    void readFile_WhenPathTraversalDetected_ThrowsSecurityException() {
        FileStorageService service = createService();
        Path outside = tempDir.resolve("..").resolve("outside.txt");

        assertThatThrownBy(() -> service.readFile(outside.toString()))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Path traversal attempt detected");
    }

    @Test
    void deleteFile_WhenPathTraversalDetected_ThrowsSecurityException() {
        FileStorageService service = createService();
        Path outside = tempDir.resolve("..").resolve("outside.txt");

        assertThatThrownBy(() -> service.deleteFile(outside.toString()))
                .isInstanceOf(SecurityException.class)
                .hasMessageContaining("Path traversal attempt detected");
    }

    private FileStorageService createService() {
        FileStorageService service = new FileStorageService();
        ReflectionTestUtils.setField(service, "baseStoragePath", tempDir.toString());
        return service;
    }
}
