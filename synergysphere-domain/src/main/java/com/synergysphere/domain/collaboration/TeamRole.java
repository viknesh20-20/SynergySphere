package com.synergysphere.domain.collaboration;

/**
 * Team role enumeration for Collaboration bounded context
 */
public enum TeamRole {
    ADMIN("Admin", "Full administrative access to the team"),
    MEMBER("Member", "Standard team member with basic permissions"),
    VIEWER("Viewer", "Read-only access to team resources");

    private final String displayName;
    private final String description;

    TeamRole(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }
}
