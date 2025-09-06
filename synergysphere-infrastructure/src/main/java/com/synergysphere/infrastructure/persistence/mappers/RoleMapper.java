package com.synergysphere.infrastructure.persistence.mappers;

import com.synergysphere.domain.identity.Role;
import com.synergysphere.domain.identity.Permission;
import com.synergysphere.infrastructure.persistence.entities.RoleEntity;
import com.synergysphere.infrastructure.persistence.entities.PermissionEntity;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapper between Role domain entity and RoleEntity JPA entity
 */
@Component
public class RoleMapper {

    public RoleEntity toEntity(Role role) {
        if (role == null) {
            return null;
        }

        RoleEntity entity = new RoleEntity(
            role.getId(),
            role.getName(),
            role.getDescription()
        );
        
        Set<PermissionEntity> permissionEntities = role.getPermissions().stream()
            .map(this::toPermissionEntity)
            .collect(Collectors.toSet());
        entity.setPermissions(permissionEntities);
        
        return entity;
    }

    public Role toDomain(RoleEntity entity) {
        if (entity == null) {
            return null;
        }

        Role role = new Role(entity.getName(), entity.getDescription());
        
        Set<Permission> permissions = entity.getPermissions().stream()
            .map(this::toPermissionDomain)
            .collect(Collectors.toSet());
        
        permissions.forEach(role::addPermission);
        
        return role;
    }

    private PermissionEntity toPermissionEntity(Permission permission) {
        return new PermissionEntity(
            permission.getId(),
            permission.getName(),
            permission.getDescription(),
            permission.getResource(),
            permission.getAction()
        );
    }

    private Permission toPermissionDomain(PermissionEntity entity) {
        return new Permission(
            entity.getName(),
            entity.getDescription(),
            entity.getResource(),
            entity.getAction()
        );
    }
}
