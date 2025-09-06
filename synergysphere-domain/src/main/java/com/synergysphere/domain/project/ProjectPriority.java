package com.synergysphere.domain.project;

/**
 * Project priority enumeration
 */
public enum ProjectPriority {
    LOW("low", 1),
    MEDIUM("medium", 2),
    HIGH("high", 3),
    URGENT("urgent", 4);

    private final String value;
    private final int level;

    ProjectPriority(String value, int level) {
        this.value = value;
        this.level = level;
    }

    public String getValue() {
        return value;
    }

    public int getLevel() {
        return level;
    }

    public static ProjectPriority fromValue(String value) {
        for (ProjectPriority priority : ProjectPriority.values()) {
            if (priority.value.equals(value)) {
                return priority;
            }
        }
        throw new IllegalArgumentException("Unknown project priority: " + value);
    }

    public boolean isHigherThan(ProjectPriority other) {
        return this.level > other.level;
    }

    public boolean isLowerThan(ProjectPriority other) {
        return this.level < other.level;
    }
}
