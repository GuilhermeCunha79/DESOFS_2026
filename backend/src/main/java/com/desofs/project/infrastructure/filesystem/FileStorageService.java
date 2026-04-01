package com.desofs.project.infrastructure.filesystem;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

@Service
public class FileStorageService {

    @Value("${app.file-storage.path:./uploads}")
    private String baseStoragePath;

    public void createStorageDirectory(String directoryPath) throws IOException {
        Path basePath = Paths.get(baseStoragePath).toAbsolutePath().normalize();
        Path resolved = basePath.resolve(Paths.get(directoryPath).normalize()).normalize();
        if (!resolved.startsWith(basePath)) {
            throw new SecurityException("Path traversal attempt detected");
        }
        Files.createDirectories(resolved);
    }

    public String storeFile(String directory, String filename, byte[] content) throws IOException {
        Path basePath = Paths.get(baseStoragePath).toAbsolutePath().normalize();
        Path dirPath = Paths.get(directory).toAbsolutePath().normalize();
        if (!dirPath.startsWith(basePath)) {
            throw new SecurityException("Path traversal attempt detected");
        }
        Files.createDirectories(dirPath);
        Path filePath = dirPath.resolve(filename).normalize();
        if (!filePath.startsWith(dirPath)) {
            throw new SecurityException("Path traversal attempt detected in filename");
        }
        Files.write(filePath, content, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING);
        return filePath.toAbsolutePath().toString();
    }

    public byte[] readFile(String filepath) throws IOException {
        Path basePath = Paths.get(baseStoragePath).toAbsolutePath().normalize();
        Path resolved = Paths.get(filepath).toAbsolutePath().normalize();
        if (!resolved.startsWith(basePath)) {
            throw new SecurityException("Path traversal attempt detected");
        }
        return Files.readAllBytes(resolved);
    }

    public void deleteFile(String filepath) throws IOException {
        Path basePath = Paths.get(baseStoragePath).toAbsolutePath().normalize();
        Path resolved = Paths.get(filepath).toAbsolutePath().normalize();
        if (!resolved.startsWith(basePath)) {
            throw new SecurityException("Path traversal attempt detected");
        }
        Files.deleteIfExists(resolved);
    }
}
