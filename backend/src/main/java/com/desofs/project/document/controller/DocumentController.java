package com.desofs.project.document.controller;

import com.desofs.project.document.dtos.DocumentDto;
import com.desofs.project.document.services.IDocumentService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/documents")
@RequiredArgsConstructor
public class DocumentController {

    private final IDocumentService documentService;

    @Value("${app.file-upload.max-size:10485760}")
    private long maxFileSize;

    @PostMapping("/upload")
    public ResponseEntity<DocumentDto> uploadDocument(@RequestParam("file") MultipartFile file,
                                                       @RequestParam(value = "departmentId", required = false) UUID departmentId,
                                                       @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        if (file.getSize() > maxFileSize) {
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).build();
        }
        DocumentDto dto = documentService.upload(file, userDetails.getUsername(), departmentId);
        return ResponseEntity.status(HttpStatus.CREATED).body(dto);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DocumentDto> getDocument(@PathVariable UUID id,
                                                    @AuthenticationPrincipal UserDetails userDetails) {
        DocumentDto dto = documentService.getDocument(id, userDetails.getUsername());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<byte[]> downloadDocument(@PathVariable UUID id,
                                                   @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        byte[] fileData = documentService.downloadDocument(id, userDetails.getUsername());
        return ResponseEntity.ok()
                .header("Content-Disposition", "attachment; filename=\"" + id + "\"")
                .body(fileData);
    }

    @GetMapping
    public ResponseEntity<List<DocumentDto>> listDocuments(@AuthenticationPrincipal UserDetails userDetails) {
        List<DocumentDto> documents = documentService.listDocuments(userDetails.getUsername());
        return ResponseEntity.ok(documents);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDocument(@PathVariable UUID id,
                                                 @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        documentService.deleteDocument(id, userDetails.getUsername());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/replace")
    public ResponseEntity<DocumentDto> replaceDocument(@PathVariable UUID id,
                                                       @RequestParam("file") MultipartFile file,
                                                       @AuthenticationPrincipal UserDetails userDetails) throws IOException {
        if (file.isEmpty()) {
            return ResponseEntity.badRequest().build();
        }
        if (file.getSize() > maxFileSize) {
            return ResponseEntity.status(HttpStatus.PAYLOAD_TOO_LARGE).build();
        }
        return ResponseEntity.ok(documentService.replaceDocument(id, file, userDetails.getUsername()));
    }
}
