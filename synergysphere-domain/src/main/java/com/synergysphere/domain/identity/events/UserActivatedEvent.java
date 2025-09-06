package com.synergysphere.domain.identity.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a user is activated
 */
public class UserActivatedEvent extends DomainEvent {
    public UserActivatedEvent(UUID userId) {
        super(userId);
    }
}
