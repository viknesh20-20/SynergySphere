package com.synergysphere.domain.filemanagement.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a file is deleted
 */
public class FileDeletedEvent extends DomainEvent {
    public FileDeletedEvent(UUID fileId) {
        super(fileId);
    }
}
