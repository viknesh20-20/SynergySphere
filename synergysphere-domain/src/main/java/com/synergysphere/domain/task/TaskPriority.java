package com.synergysphere.domain.task;

/**
 * Task priority enumeration
 */
public enum TaskPriority {
    LOW("low", 1),
    MEDIUM("medium", 2),
    HIGH("high", 3),
    URGENT("urgent", 4);

    private final String value;
    private final int level;

    TaskPriority(String value, int level) {
        this.value = value;
        this.level = level;
    }

    public String getValue() {
        return value;
    }

    public int getLevel() {
        return level;
    }

    public static TaskPriority fromValue(String value) {
        for (TaskPriority priority : TaskPriority.values()) {
            if (priority.value.equals(value)) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Unknown task priority: " + value);
    }

    public boolean isHigherThan(TaskPriority other) {
        return this.level > other.level;
    }

    public boolean isLowerThan(TaskPriority other) {
        return this.level < other.level;
    }

    public String getColorCode() {
        switch (this) {
            case LOW: return "#10B981"; // Green
            case MEDIUM: return "#3B82F6"; // Blue
            case HIGH: return "#F59E0B"; // Orange
            case URGENT: return "#EF4444"; // Red
            default: return "#6B7280"; // Gray
        }
    }
}
