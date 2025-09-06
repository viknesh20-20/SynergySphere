package com.synergysphere.domain.identity;

import com.synergysphere.domain.shared.Entity;

/**
 * Permission entity for Identity & Access bounded context
 */
public class Permission extends Entity {
    private String name;
    private String description;
    private String resource;
    private String action;

    // Private constructor for JPA
    private Permission() {
        super();
    }

    public Permission(String name, String description, String resource, String action) {
        super();
        this.name = name;
        this.description = description;
        this.resource = resource;
        this.action = action;
    }

    // Getters
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getResource() { return resource; }
    public String getAction() { return action; }
}
