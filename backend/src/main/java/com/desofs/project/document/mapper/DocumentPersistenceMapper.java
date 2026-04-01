package com.desofs.project.document.mapper;

import com.desofs.project.department.dbSchema.DepartmentEntity;
import com.desofs.project.department.model.Department;
import com.desofs.project.document.dbSchema.DocumentEntity;
import com.desofs.project.document.model.Document;
import com.desofs.project.user.dbSchema.UserEntity;
import com.desofs.project.user.model.User;
import org.springframework.stereotype.Component;

@Component
public class DocumentPersistenceMapper {

    public Document toDomain(DocumentEntity entity) {
        if (entity == null) {
            return null;
        }
        return Document.builder()
                .id(entity.getId())
                .filename(entity.getFilename())
                .filepath(entity.getFilepath())
                .contentType(entity.getContentType())
                .size(entity.getSize())
                .owner(toDomainUserShallow(entity.getOwner()))
                .department(toDomainDepartmentShallow(entity.getDepartment()))
                .createdAt(entity.getCreatedAt())
                .build();
    }

    public DocumentEntity toEntity(Document domain) {
        if (domain == null) {
            return null;
        }
        return DocumentEntity.builder()
                .id(domain.getId())
                .filename(domain.getFilename())
                .filepath(domain.getFilepath())
                .contentType(domain.getContentType())
                .size(domain.getSize())
                .owner(toUserEntityRef(domain.getOwner()))
                .department(toDepartmentEntityRef(domain.getDepartment()))
                .createdAt(domain.getCreatedAt())
                .build();
    }

    private User toDomainUserShallow(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        return User.builder().id(entity.getId()).username(entity.getUsername()).role(entity.getRole()).build();
    }

    private Department toDomainDepartmentShallow(DepartmentEntity entity) {
        if (entity == null) {
            return null;
        }
        return Department.builder()
                .id(entity.getId())
                .name(entity.getName())
                .managers(toDomainManagerRefs(entity))
                .build();
    }

    private java.util.Set<User> toDomainManagerRefs(DepartmentEntity entity) {
        if (entity.getManagers() == null) {
            return java.util.Set.of();
        }
        return entity.getManagers().stream()
                .map(u -> User.builder().id(u.getId()).build())
                .collect(java.util.stream.Collectors.toSet());
    }

    private UserEntity toUserEntityRef(User domain) {
        if (domain == null) {
            return null;
        }
        return UserEntity.builder().id(domain.getId()).build();
    }

    private DepartmentEntity toDepartmentEntityRef(Department domain) {
        if (domain == null) {
            return null;
        }
        return DepartmentEntity.builder().id(domain.getId()).build();
    }
}
