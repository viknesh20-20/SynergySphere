package com.synergysphere.domain.communication.valueobjects;

/**
 * Message type enumeration for Communication bounded context
 */
public enum MessageType {
    TEXT("Text", "Regular text message"),
    FILE("File", "File attachment message"),
    IMAGE("Image", "Image attachment message"),
    SYSTEM("System", "System-generated message");

    private final String displayName;
    private final String description;

    MessageType(String displayName, String description) {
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
