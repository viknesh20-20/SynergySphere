package com.synergysphere.infrastructure.persistence.mappers;

import com.synergysphere.domain.identity.User;
import com.synergysphere.domain.identity.Role;
import com.synergysphere.domain.identity.Permission;
import com.synergysphere.domain.identity.valueobjects.Email;
import com.synergysphere.domain.identity.valueobjects.Password;
import com.synergysphere.infrastructure.persistence.entities.UserEntity;
import com.synergysphere.infrastructure.persistence.entities.RoleEntity;
import com.synergysphere.infrastructure.persistence.entities.PermissionEntity;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.stream.Collectors;

/**
 * Mapper between User domain model and UserEntity
 */
@Component
public class UserMapper {

    public UserEntity toEntity(User user) {
        UserEntity entity = new UserEntity(
            user.getId(),
            user.getFirstName(),
            user.getLastName(),
            user.getEmail().getValue(),
            user.getPassword().getHashedValue()
        );
        
        entity.setIsActive(user.isActive());
        entity.setIsEmailVerified(user.isEmailVerified());
        entity.setCreatedAt(user.getCreatedAt());
        entity.setUpdatedAt(user.getUpdatedAt());
        entity.setVersion(user.getVersion());
        
        // Map roles
        Set<RoleEntity> roleEntities = user.getRoles().stream()
            .map(this::toRoleEntity)
            .collect(Collectors.toSet());
        entity.setRoles(roleEntities);
        
        return entity;
    }

    public User toDomain(UserEntity entity) {
        // Create user using reflection or a factory method
        User user = createUser(entity);
        
        // Set roles
        Set<Role> roles = entity.getRoles().stream()
            .map(this::toRoleDomain)
            .collect(Collectors.toSet());
        
        roles.forEach(user::addRole);
        
        return user;
    }

    private User createUser(UserEntity entity) {
        Email email = new Email(entity.getEmail());
        Password password = Password.fromHash(entity.getPasswordHash());

        return new User(
            entity.getId(),
            entity.getFirstName(),
            entity.getLastName(),
            email,
            password,
            entity.getIsActive() != null ? entity.getIsActive() : true,
            entity.getIsEmailVerified() != null ? entity.getIsEmailVerified() : false
        );
    }

    private RoleEntity toRoleEntity(Role role) {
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

    private Role toRoleDomain(RoleEntity entity) {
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
