package com.synergysphere.domain.identity;

import com.synergysphere.domain.shared.Entity;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Role entity for Identity & Access bounded context
 */
public class Role extends Entity {
    private String name;
    private String description;
    private Set<Permission> permissions;

    // Private constructor for JPA
    private Role() {
        super();
        this.permissions = new HashSet<>();
    }

    public Role(String name, String description) {
        super();
        this.name = name;
        this.description = description;
        this.permissions = new HashSet<>();
    }

    public void addPermission(Permission permission) {
        this.permissions.add(permission);
        markAsUpdated();
    }

    public void removePermission(Permission permission) {
        this.permissions.remove(permission);
        markAsUpdated();
    }

    public boolean hasPermission(String permissionName) {
        return permissions.stream().anyMatch(permission -> permission.getName().equals(permissionName));
    }

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public Set<Permission> getPermissions() { return new HashSet<>(permissions); }
}
