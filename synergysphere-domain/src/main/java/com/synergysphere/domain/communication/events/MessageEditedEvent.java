package com.synergysphere.domain.communication.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a message is edited
 */
public class MessageEditedEvent extends DomainEvent {
    private final String newContent;

    public MessageEditedEvent(UUID messageId, String newContent) {
        super(messageId);
        this.newContent = newContent;
    }

    public String getNewContent() {
        return newContent;
    }
}
