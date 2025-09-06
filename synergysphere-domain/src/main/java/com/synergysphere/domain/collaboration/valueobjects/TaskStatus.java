package com.synergysphere.domain.collaboration.valueobjects;

/**
 * Task status enumeration for Collaboration bounded context
 */
public enum TaskStatus {
    TODO("To Do", "Task is ready to be worked on"),
    IN_PROGRESS("In Progress", "Task is currently being worked on"),
    DONE("Done", "Task has been completed");

    private final String displayName;
    private final String description;

    TaskStatus(String displayName, String description) {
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
