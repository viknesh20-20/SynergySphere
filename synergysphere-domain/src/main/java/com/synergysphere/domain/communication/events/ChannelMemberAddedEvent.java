package com.synergysphere.domain.communication.events;

import com.synergysphere.domain.shared.DomainEvent;

import java.util.UUID;

/**
 * Domain event fired when a member is added to a channel
 */
public class ChannelMemberAddedEvent extends DomainEvent {
    private final UUID channelId;
    private final UUID userId;
    private final String role;

    public ChannelMemberAddedEvent(UUID channelId, UUID userId, String role) {
        super(channelId);
        this.channelId = channelId;
        this.userId = userId;
        this.role = role;
    }

    public UUID getChannelId() {
        return channelId;
    }

    public UUID getUserId() {
        return userId;
    }

    public String getRole() {
        return role;
    }

    @Override
    public String toString() {
        return "ChannelMemberAddedEvent{" +
                "channelId=" + channelId +
                ", userId=" + userId +
                ", role='" + role + '\'' +
                ", occurredOn=" + getOccurredOn() +
                '}';
    }
}
