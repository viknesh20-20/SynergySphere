package com.synergysphere.domain.filemanagement;

import com.synergysphere.domain.shared.AggregateRoot;
import com.synergysphere.domain.filemanagement.events.FileUploadedEvent;
import com.synergysphere.domain.filemanagement.events.FileDeletedEvent;
import com.synergysphere.domain.filemanagement.events.FileAccessGrantedEvent;
import com.synergysphere.domain.filemanagement.valueobjects.FileType;
import com.synergysphere.domain.filemanagement.valueobjects.AccessLevel;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * FileMetadata aggregate root for FileManagement bounded context
 */
public class FileMetadata extends AggregateRoot {
    private String originalName;
    private String storedName;
    private String storagePath;
    private FileType fileType;
    private long fileSize;
    private String mimeType;
    private String checksum;
    private UUID uploadedById;
    private UUID teamId;
    private UUID projectId; // Optional - can be null for team-level files
    private Map<UUID, AccessLevel> userAccess;
    private boolean isDeleted;
    private LocalDateTime deletedAt;

    // Private constructor for JPA
    private FileMetadata() {
        super();
        this.userAccess = new HashMap<>();
    }

    public FileMetadata(String originalName, String storedName, String storagePath, 
                       FileType fileType, long fileSize, String mimeType, String checksum,
                       UUID uploadedById, UUID teamId, UUID projectId) {
        super();
        this.originalName = originalName;
        this.storedName = storedName;
        this.storagePath = storagePath;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.mimeType = mimeType;
        this.checksum = checksum;
        this.uploadedById = uploadedById;
        this.teamId = teamId;
        this.projectId = projectId;
        this.userAccess = new HashMap<>();
        this.isDeleted = false;
        
        // Uploader gets full access by default
        this.userAccess.put(uploadedById, AccessLevel.FULL);
        
        addDomainEvent(new FileUploadedEvent(getId(), originalName, fileType, uploadedById, teamId));
    }

    public void grantAccess(UUID userId, AccessLevel accessLevel) {
        this.userAccess.put(userId, accessLevel);
        markAsUpdated();
        addDomainEvent(new FileAccessGrantedEvent(getId(), userId, accessLevel));
    }

    public void revokeAccess(UUID userId) {
        this.userAccess.remove(userId);
        markAsUpdated();
    }

    public boolean canUserAccess(UUID userId, AccessLevel requiredLevel) {
        AccessLevel userLevel = userAccess.get(userId);
        return userLevel != null && userLevel.getLevel() >= requiredLevel.getLevel();
    }

    public void delete() {
        if (!isDeleted) {
            this.isDeleted = true;
            this.deletedAt = LocalDateTime.now();
            markAsUpdated();
            addDomainEvent(new FileDeletedEvent(getId()));
        }
    }

    public boolean isImage() {
        return fileType == FileType.IMAGE;
    }

    public boolean isDocument() {
        return fileType == FileType.DOCUMENT;
    }

    public String getFileExtension() {
        int lastDotIndex = originalName.lastIndexOf('.');
        return lastDotIndex > 0 ? originalName.substring(lastDotIndex + 1).toLowerCase() : "";
    }

    // Getters
    public String getOriginalName() { return originalName; }
    public String getStoredName() { return storedName; }
    public String getStoragePath() { return storagePath; }
    public FileType getFileType() { return fileType; }
    public long getFileSize() { return fileSize; }
    public String getMimeType() { return mimeType; }
    public String getChecksum() { return checksum; }
    public UUID getUploadedById() { return uploadedById; }
    public UUID getTeamId() { return teamId; }
    public UUID getProjectId() { return projectId; }
    public Map<UUID, AccessLevel> getUserAccess() { return new HashMap<>(userAccess); }
    public boolean isDeleted() { return isDeleted; }
    public LocalDateTime getDeletedAt() { return deletedAt; }
}
