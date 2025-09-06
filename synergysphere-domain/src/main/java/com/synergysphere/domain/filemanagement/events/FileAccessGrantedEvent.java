package com.synergysphere.domain.filemanagement.events;

import com.synergysphere.domain.shared.DomainEvent;
import com.synergysphere.domain.filemanagement.valueobjects.AccessLevel;

import java.util.UUID;

/**
 * Domain event fired when file access is granted to a user
 */
public class FileAccessGrantedEvent extends DomainEvent {
    private final UUID userId;
    private final AccessLevel accessLevel;

    public FileAccessGrantedEvent(UUID fileId, UUID userId, AccessLevel accessLevel) {
        super(fileId);
        this.userId = userId;
        this.accessLevel = accessLevel;
    }

    public UUID getUserId() {
        return userId;
    }

    public AccessLevel getAccessLevel() {
        return accessLevel;
    }
}
