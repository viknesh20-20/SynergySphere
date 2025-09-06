package com.synergysphere.domain.collaboration.valueobjects;

/**
 * Task priority enumeration for Collaboration bounded context
 */
public enum TaskPriority {
    LOW("Low", "Low priority task", 1),
    MEDIUM("Medium", "Medium priority task", 2),
    HIGH("High", "High priority task", 3),
    URGENT("Urgent", "Urgent priority task", 4);

    private final String displayName;
    private final String description;
    private final int level;

    TaskPriority(String displayName, String description, int level) {
        this.displayName = displayName;
        this.description = description;
        this.level = level;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public int getLevel() {
        return level;
    }
}
