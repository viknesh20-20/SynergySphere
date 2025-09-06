package com.synergysphere.domain.communication.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a member joins a channel
 */
public class MemberJoinedChannelEvent extends DomainEvent {
    private final UUID userId;

    public MemberJoinedChannelEvent(UUID channelId, UUID userId) {
        super(channelId);
        this.userId = userId;
    }

    public UUID getUserId() {
        return userId;
    }
}
