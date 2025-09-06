package com.synergysphere.domain.communication.valueobjects;

/**
 * Channel type enumeration for Communication bounded context
 */
public enum ChannelType {
    PUBLIC("Public", "Open to all team members"),
    PRIVATE("Private", "Invitation-only channel"),
    DIRECT("Direct", "Direct message between users");

    private final String displayName;
    private final String description;

    ChannelType(String displayName, String description) {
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
