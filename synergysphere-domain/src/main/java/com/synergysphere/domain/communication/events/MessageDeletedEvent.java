package com.synergysphere.domain.communication.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a message is deleted
 */
public class MessageDeletedEvent extends DomainEvent {
    public MessageDeletedEvent(UUID messageId) {
        super(messageId);
    }
}
