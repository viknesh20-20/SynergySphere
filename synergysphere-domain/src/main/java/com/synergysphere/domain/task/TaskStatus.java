package com.synergysphere.domain.task;

/**
 * Task status enumeration
 */
public enum TaskStatus {
    TODO("todo"),
    IN_PROGRESS("in-progress"),
    REVIEW("review"),
    DONE("done"),
    CANCELLED("cancelled");

    private final String value;

    TaskStatus(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static TaskStatus fromValue(String value) {
        for (TaskStatus status : TaskStatus.values()) {
            if (status.value.equals(value)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Unknown task status: " + value);
    }

    public boolean isCompleted() {
        return this == DONE;
    }

    public boolean isCancelled() {
        return this == CANCELLED;
    }

    public boolean isActive() {
        return this == IN_PROGRESS || this == REVIEW;
    }

    public boolean canTransitionTo(TaskStatus newStatus) {
        switch (this) {
            case TODO:
                return newStatus == IN_PROGRESS || newStatus == CANCELLED;
            case IN_PROGRESS:
                return newStatus == REVIEW || newStatus == DONE || newStatus == TODO || newStatus == CANCELLED;
            case REVIEW:
                return newStatus == DONE || newStatus == IN_PROGRESS || newStatus == CANCELLED;
            case DONE:
                return newStatus == IN_PROGRESS; // Can reopen completed tasks
            case CANCELLED:
                return newStatus == TODO || newStatus == IN_PROGRESS;
            default:
                return false;
        }
    }
}
