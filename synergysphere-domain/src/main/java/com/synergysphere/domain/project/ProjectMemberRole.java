package com.synergysphere.domain.project;

/**
 * Project member role enumeration with granular permissions
 */
public enum ProjectMemberRole {
    OWNER("owner"),
    ADMIN("admin"),
    MEMBER("member"),
    VIEWER("viewer");

    private final String value;

    ProjectMemberRole(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static ProjectMemberRole fromValue(String value) {
        for (ProjectMemberRole role : ProjectMemberRole.values()) {
            if (role.value.equals(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown project member role: " + value);
    }

    public boolean canEditProject() {
        return this == OWNER || this == ADMIN;
    }

    public boolean canManageMembers() {
        return this == OWNER || this == ADMIN;
    }

    public boolean canManageColumns() {
        return this == OWNER || this == ADMIN;
    }

    public boolean canEditTasks() {
        return this == OWNER || this == ADMIN || this == MEMBER;
    }

    public boolean canDeleteTasks() {
        return this == OWNER || this == ADMIN;
    }

    public boolean canCreateTasks() {
        return this == OWNER || this == ADMIN || this == MEMBER;
    }

    public boolean canViewProject() {
        return true; // All roles can view project
    }

    public boolean canViewTimeTracking() {
        return true; // All roles can view time tracking by default
    }

    public boolean canManageCustomFields() {
        return this == OWNER || this == ADMIN;
    }

    public boolean isHigherThan(ProjectMemberRole other) {
        return this.ordinal() < other.ordinal(); // Lower ordinal = higher privilege
    }
}
