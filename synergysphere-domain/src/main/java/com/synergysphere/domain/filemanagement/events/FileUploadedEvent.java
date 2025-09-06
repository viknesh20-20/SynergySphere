package com.synergysphere.domain.filemanagement.events;

import com.synergysphere.domain.shared.DomainEvent;
import com.synergysphere.domain.filemanagement.valueobjects.FileType;

import java.util.UUID;

/**
 * Domain event fired when a file is uploaded
 */
public class FileUploadedEvent extends DomainEvent {
    private final String fileName;
    private final FileType fileType;
    private final UUID uploadedById;
    private final UUID teamId;

    public FileUploadedEvent(UUID fileId, String fileName, FileType fileType, 
                           UUID uploadedById, UUID teamId) {
        super(fileId);
        this.fileName = fileName;
        this.fileType = fileType;
        this.uploadedById = uploadedById;
        this.teamId = teamId;
    }

    public String getFileName() {
        return fileName;
    }

    public FileType getFileType() {
        return fileType;
    }

    public UUID getUploadedById() {
        return uploadedById;
    }

    public UUID getTeamId() {
        return teamId;
    }
}
