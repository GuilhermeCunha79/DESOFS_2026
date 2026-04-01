package com.desofs.project.document.repositories;

import com.desofs.project.document.model.Document;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface DocumentRepository {
    Document save(Document document);
    List<Document> findAll();
    Optional<Document> findById(UUID id);
    void delete(Document document);
    void deleteAll();
    List<Document> findByOwnerId(UUID ownerId);
}
