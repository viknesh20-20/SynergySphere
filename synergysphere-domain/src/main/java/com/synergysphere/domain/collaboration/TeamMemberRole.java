package com.synergysphere.domain.collaboration;

/**
 * Team member role enumeration with hierarchical permissions
 */
public enum TeamMemberRole {
    OWNER("owner"),
    ADMIN("admin"),
    MEMBER("member"),
    VIEWER("viewer");

    private final String value;

    TeamMemberRole(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static TeamMemberRole fromValue(String value) {
        for (TeamMemberRole role : TeamMemberRole.values()) {
            if (role.value.equals(value)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Unknown team member role: " + value);
    }

    public boolean canManageTeam() {
        return this == OWNER || this == ADMIN;
    }

    public boolean canManageMembers() {
        return this == OWNER || this == ADMIN;
    }

    public boolean canCreateProjects() {
        return this == OWNER || this == ADMIN || this == MEMBER;
    }

    public boolean canViewTeam() {
        return true; // All roles can view team
    }

    public boolean isHigherThan(TeamMemberRole other) {
        return this.ordinal() < other.ordinal(); // Lower ordinal = higher privilege
    }
}
