package com.synergysphere.domain.project;

/**
 * Project status enumeration
 */
public enum ProjectStatus {
    PLANNING("planning"),
    ACTIVE("active"),
    ON_HOLD("on-hold"),
    COMPLETED("completed"),
    CANCELLED("cancelled");

    private final String value;

    ProjectStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static ProjectStatus fromValue(String value) {
        for (ProjectStatus status : ProjectStatus.values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown project status: " + value);
    }

    public boolean isActive() {
        return this == ACTIVE;
    }

    public boolean isCompleted() {
        return this == COMPLETED;
    }

    public boolean isCancelled() {
        return this == CANCELLED;
    }

    public boolean canTransitionTo(ProjectStatus newStatus) {
        switch (this) {
            case PLANNING:
                return newStatus == ACTIVE || newStatus == CANCELLED;
            case ACTIVE:
                return newStatus == ON_HOLD || newStatus == COMPLETED || newStatus == CANCELLED;
            case ON_HOLD:
                return newStatus == ACTIVE || newStatus == CANCELLED;
            case COMPLETED:
                return newStatus == ACTIVE; // Can reopen completed projects
            case CANCELLED:
                return newStatus == PLANNING || newStatus == ACTIVE;
            default:
                return false;
        }
    }
}
