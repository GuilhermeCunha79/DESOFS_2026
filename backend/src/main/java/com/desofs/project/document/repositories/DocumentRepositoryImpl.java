package com.desofs.project.document.repositories;

import com.desofs.project.document.mapper.DocumentPersistenceMapper;
import com.desofs.project.document.dbSchema.DocumentEntity;
import com.desofs.project.document.model.Document;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DocumentRepositoryImpl implements DocumentRepository {

    private final DocumentPersistenceMapper persistenceMapper;
    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    public Document save(Document document) {
        DocumentEntity entity = persistenceMapper.toEntity(document);
        DocumentEntity saved;
        if (entity.getId() == null) {
            entityManager.persist(entity);
            saved = entity;
        } else {
            saved = entityManager.merge(entity);
        }
        return persistenceMapper.toDomain(saved);
    }

    @Override
    public List<Document> findAll() {
        return entityManager.createQuery("SELECT d FROM DocumentEntity d", DocumentEntity.class)
                .getResultList()
                .stream()
                .map(persistenceMapper::toDomain)
                .toList();
    }

    @Override
    public Optional<Document> findById(UUID id) {
        return Optional.ofNullable(entityManager.find(DocumentEntity.class, id)).map(persistenceMapper::toDomain);
    }

    @Override
    @Transactional
    public void delete(Document document) {
        DocumentEntity entity = entityManager.find(DocumentEntity.class, document.getId());
        if (entity != null) {
            entityManager.remove(entity);
        }
    }

    @Override
    @Transactional
    public void deleteAll() {
        for (DocumentEntity entity : entityManager.createQuery("SELECT d FROM DocumentEntity d", DocumentEntity.class).getResultList()) {
            entityManager.remove(entity);
        }
    }

    @Override
    public List<Document> findByOwnerId(UUID ownerId) {
        return entityManager.createQuery(
                        "SELECT d FROM DocumentEntity d WHERE d.owner.id = :ownerId", DocumentEntity.class)
                .setParameter("ownerId", ownerId)
                .getResultList()
                .stream()
                .map(persistenceMapper::toDomain)
                .toList();
    }
}
