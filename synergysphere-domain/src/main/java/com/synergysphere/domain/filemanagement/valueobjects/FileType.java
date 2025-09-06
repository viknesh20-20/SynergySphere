package com.synergysphere.domain.filemanagement.valueobjects;

/**
 * File type enumeration for FileManagement bounded context
 */
public enum FileType {
    DOCUMENT("Document", "Text documents, PDFs, presentations"),
    IMAGE("Image", "Image files (JPEG, PNG, GIF, etc.)"),
    VIDEO("Video", "Video files"),
    AUDIO("Audio", "Audio files"),
    ARCHIVE("Archive", "Compressed files (ZIP, RAR, etc.)"),
    OTHER("Other", "Other file types");

    private final String displayName;
    private final String description;

    FileType(String displayName, String description) {
        this.displayName = displayName;
        this.description = description;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getDescription() {
        return description;
    }

    public static FileType fromMimeType(String mimeType) {
        if (mimeType == null) return OTHER;
        
        String type = mimeType.toLowerCase();
        if (type.startsWith("image/")) return IMAGE;
        if (type.startsWith("video/")) return VIDEO;
        if (type.startsWith("audio/")) return AUDIO;
        if (type.contains("pdf") || type.contains("document") || type.contains("text")) return DOCUMENT;
        if (type.contains("zip") || type.contains("rar") || type.contains("archive")) return ARCHIVE;
        
        return OTHER;
    }
}
