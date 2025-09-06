package com.synergysphere.domain.identity.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a user is deactivated
 */
public class UserDeactivatedEvent extends DomainEvent {
    public UserDeactivatedEvent(UUID userId) {
        super(userId);
    }
}
