package com.synergysphere.domain.task;

/**
 * Task dependency type enumeration
 */
public enum TaskDependencyType {
    BLOCKS("blocks"),
    RELATES_TO("relates_to");

    private final String value;

    TaskDependencyType(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static TaskDependencyType fromValue(String value) {
        for (TaskDependencyType type : TaskDependencyType.values()) {
            if (type.value.equals(value)) {
                return type;
            }
        }
        throw new IllegalArgumentException("Unknown task dependency type: " + value);
    }

    public boolean isBlocking() {
        return this == BLOCKS;
    }

    public boolean isRelated() {
        return this == RELATES_TO;
    }
}
