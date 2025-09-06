package com.synergysphere.domain.identity.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a user is created
 */
public class UserCreatedEvent extends DomainEvent {
    private final String email;

    public UserCreatedEvent(UUID userId, String email) {
        super(userId);
        this.email = email;
    }

    public String getEmail() {
        return email;
    }
}
