package com.synergysphere.domain.collaboration;

/**
 * Team size enumeration for categorizing teams
 */
public enum TeamSize {
    SMALL("small"),
    MEDIUM("medium"),
    LARGE("large"),
    ENTERPRISE("enterprise");

    private final String value;

    TeamSize(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public static TeamSize fromValue(String value) {
        for (TeamSize size : TeamSize.values()) {
            if (size.value.equals(value)) {
                return size;
            }
        }
        throw new IllegalArgumentException("Unknown team size: " + value);
    }
}
