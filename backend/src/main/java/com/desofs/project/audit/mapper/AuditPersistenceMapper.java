package com.desofs.project.audit.mapper;

import com.desofs.project.audit.dbSchema.AuditLogEntity;
import com.desofs.project.audit.model.AuditLog;
import org.springframework.stereotype.Component;

@Component
public class AuditPersistenceMapper {
    public AuditLog toDomain(AuditLogEntity entity) {
        if (entity == null) {
            return null;
        }
        return AuditLog.builder()
                .id(entity.getId())
                .action(entity.getAction())
                .entityType(entity.getEntityType())
                .entityId(entity.getEntityId())
                .userId(entity.getUserId())
                .details(entity.getDetails())
                .timestamp(entity.getTimestamp())
                .build();
    }

    public AuditLogEntity toEntity(AuditLog log) {
        if (log == null) {
            return null;
        }
        return AuditLogEntity.builder()
                .id(log.getId())
                .action(log.getAction())
                .entityType(log.getEntityType())
                .entityId(log.getEntityId())
                .userId(log.getUserId())
                .details(log.getDetails())
                .timestamp(log.getTimestamp())
                .build();
    }
}
