package com.synergysphere.domain.collaboration.valueobjects;

/**
 * Project status enumeration for Collaboration bounded context
 */
public enum ProjectStatus {
    PLANNING("Planning", "Project is in planning phase"),
    IN_PROGRESS("In Progress", "Project is actively being worked on"),
    COMPLETED("Completed", "Project has been completed successfully"),
    CANCELLED("Cancelled", "Project has been cancelled");

    private final String displayName;
    private final String description;

    ProjectStatus(String displayName, String description) {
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
