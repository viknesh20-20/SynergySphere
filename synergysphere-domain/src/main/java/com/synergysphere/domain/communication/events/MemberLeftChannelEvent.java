package com.synergysphere.domain.communication.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a member leaves a channel
 */
public class MemberLeftChannelEvent extends DomainEvent {
    private final UUID userId;

    public MemberLeftChannelEvent(UUID channelId, UUID userId) {
        super(channelId);
        this.userId = userId;
    }

    public UUID getUserId() {
        return userId;
    }
}
