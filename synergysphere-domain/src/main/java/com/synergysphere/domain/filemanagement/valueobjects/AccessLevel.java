package com.synergysphere.domain.filemanagement.valueobjects;

/**
 * Access level enumeration for FileManagement bounded context
 */
public enum AccessLevel {
    READ("Read", "Can view and download the file", 1),
    WRITE("Write", "Can view, download, and modify the file", 2),
    FULL("Full", "Can view, download, modify, and delete the file", 3);

    private final String displayName;
    private final String description;
    private final int level;

    AccessLevel(String displayName, String description, int level) {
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
